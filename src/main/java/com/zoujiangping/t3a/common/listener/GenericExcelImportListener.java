package com.zoujiangping.t3a.common.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.zoujiangping.t3a.common.constant.BizConstant;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

// 通用监听器只管怎么分批；
@Slf4j
public class GenericExcelImportListener<T> extends AnalysisEventListener<T> {

    // 缓存的数据列表
    private final List<T> cachedDataList = new ArrayList<>(BizConstant.BATCH_MAX_COUNT);

    // 收集导入失败的行号和原因
    @Getter
    private final List<String> failureMsgs = new ArrayList<>();

    // 数据转换逻辑：由外部传入 (Excel DTO -> 数据库 PO)
    private final Function<T, ?> dataConverter;

    // 批量保存逻辑：由外部传入 (接收一个 List<PO> 进行保存)
    private final Consumer<List<?>> batchSaveAction;

    // 获取处理总数
    // 记录总共处理了多少行
    @Getter
    private int processedCount = 0;

    /**
     * 构造器注入业务逻辑
     * @param dataConverter 单条数据转换规则 (dto -> po)
     * @param batchSaveAction 批量保存动作 (list -> void)
     */
    public GenericExcelImportListener(Function<T, ?> dataConverter, Consumer<List<?>> batchSaveAction) {
        this.dataConverter = dataConverter;
        this.batchSaveAction = batchSaveAction;
    }

    @Override
    public void invoke(T data, AnalysisContext context) {
        processedCount++; // 每解析一行就累加
        Integer rowIndex = context.readRowHolder().getRowIndex() + 1;

        // 这里可以做最基础的校验，或者在外部转换逻辑里做
        if (data == null) {
            failureMsgs.add(String.format("第 %d 行：读取到的数据为空", rowIndex));
            return;
        }

        cachedDataList.add(data);

        // 达到阈值后批量处理
        if (cachedDataList.size() >= BizConstant.BATCH_MAX_COUNT) {
            saveData();
            cachedDataList.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 处理剩余不足 BATCH_COUNT 的数据
        if (!cachedDataList.isEmpty()) {
            saveData();
            cachedDataList.clear();
        }
        log.info("所有数据解析完成！共 {} 行，失败 {} 行",
                context.getTotalCount(), failureMsgs.size());
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex() + 1;
        if (exception instanceof ExcelDataConvertException) {
            failureMsgs.add(String.format("第 %d 行：数据格式转换失败，请检查是否填写了非法字符", rowIndex));
        } else {
            failureMsgs.add(String.format("第 %d 行：解析发生未知异常", rowIndex));
        }
    }

    /**
     * 执行批量转换与保存
     */
    public void saveData() {
        if (CollectionUtils.isEmpty(cachedDataList)) return;

        // 1. 调用外部传入的转换逻辑，将 DTO 转为 PO
        List<?> poList = cachedDataList.stream()
                .map(dataConverter)
                .toList();

        // 2. 调用外部传入的保存逻辑，批量入库
        try {
            batchSaveAction.accept(poList);
        } catch (Exception e) {
            log.error("批量保存数据失败", e);
            // 如果整批失败，可以记录这一批次的起始行号等（此处简化处理）
            failureMsgs.add("有一批次数据保存失败，请检查数据库或业务规则");
        }
    }

}
