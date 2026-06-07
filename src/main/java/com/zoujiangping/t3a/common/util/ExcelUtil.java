package com.zoujiangping.t3a.common.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.zoujiangping.t3a.common.constant.BizConstant;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// 工具类只管怎么读 Excel；
// 导入时收集失败数据 -> 前端获知有失败 -> 前端请求下载错误报告 -> 后端使用新工具类导出带错误原因的 Excel。
public class ExcelUtil<T> {
    private final Class<T> clazz;

    public ExcelUtil(Class<T> clazz) {
        this.clazz = clazz;
    }

    /**
     * 导出 Excel（适配 HttpServletResponse 流式下载）
     */
    public void exportExcel(HttpServletResponse response, List<T> data, String fileName) throws IOException {
        setResponseHeader(response, fileName);
        // 增加自动列宽策略，解决导出列宽过窄的问题
        EasyExcel.write(response.getOutputStream(), clazz)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("数据列表")
                .doWrite(data);
    }

    /**
     * 导出带有错误信息的 Excel
     * 场景：导入失败后，用户希望下载一个包含“错误原因”列的 Excel 进行修正。
     * @param response 响应对象
     * @param data 包含错误信息的数据列表（通常是 VO，比原 DTO 多一个 errorMsg 字段）
     * @param fileName 文件名
     */
    public void exportExcelWithErrors(HttpServletResponse response, List<T> data, String fileName) throws IOException {
        setResponseHeader(response, fileName);

        // 1. 注册自动列宽策略
        // 2. 这里可以注册自定义的 WriteHandler 来给有错误的行标红（需额外实现 StyleStrategy）
        // 为了保持简洁，这里先使用默认样式，重点在于数据结构中包含 error 列
        EasyExcel.write(response.getOutputStream(), clazz)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("导入结果反馈")
                .doWrite(data);
    }

    /**
     * 大数据量流式导出（分页写入模式，彻底解决 OOM）
     * @param response 响应对象
     * @param fileName 文件名
     * @param pageSize 每次从数据库拉取的条数（建议 500-2000）
     * @param provider 数据提供者：传入当前页码和每页大小，返回该页的数据列表
     */
    public void exportExcelWithPage(HttpServletResponse response, String fileName, int pageSize,
                                    PageDataProvider<T> provider) throws IOException {
        setResponseHeader(response, fileName);

        // 使用 try-with-resources 确保 ExcelWriter 资源安全释放
        try (var excelWriter = EasyExcel.write(response.getOutputStream(), clazz)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy()).build()) {
            WriteSheet writeSheet = EasyExcel.writerSheet("数据列表").build();

            int pageNum = 1;
            List<T> dataList;
            do {
                // 1. 回调业务层的分页查询逻辑
                dataList = provider.getPageData(pageNum, pageSize);

                // 2. 批次追加写入（EasyExcel 会在写入后自动清理这部分数据的内存）
                if (dataList != null && !dataList.isEmpty()) {
                    excelWriter.write(dataList, writeSheet);
                }

                pageNum++;
                // 3. 如果本次查出的数据少于 pageSize，说明已经是最后一页了，跳出循环
            } while (dataList != null && dataList.size() == pageSize);
        }
    }

    /**
     * 下载导入模板（生成只有表头的空 Excel，无示例数据，只有表头）
     */
    public void importTemplateExcel(HttpServletResponse response, String fileName) throws IOException {
        setResponseHeader(response, fileName + "_模板");
        // 传入空集合，导出的 Excel 就只有 @ExcelProperty 定义的表头
        EasyExcel.write(response.getOutputStream(), clazz)
                .sheet("数据列表")
                .doWrite(new ArrayList<>());
    }

    /**
     * 下载导入模板（带示例数据）
     * @param exampleData 传入一行示例数据，如果为 null 则只导出表头
     */
    public void importTemplateExcel(HttpServletResponse response, String fileName, T exampleData) throws IOException {
        setResponseHeader(response, fileName + "_模板");

        List<T> templateData = new ArrayList<>();
        if (exampleData != null) {
            // 添加示例行
            templateData.add(exampleData);
        }

        EasyExcel.write(response.getOutputStream(), clazz)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("数据列表")
                .doWrite(templateData);
    }

    /**
     * 导入 Excel（直接接收 MultipartFile，Controller 调用更简洁，适用于小数据量）
     */
    public List<T> importExcel(MultipartFile file) throws IOException {
        validateFile(file);
        try (InputStream inputStream = file.getInputStream()) {
            return EasyExcel.read(inputStream).head(clazz).sheet().doReadSync();
        }
    }

    /**
     * 导入 Excel（流式读取，适用于大数据量）
     * 通过传入 ReadListener 实现逐行解析、分批入库，避免 OOM。
     */
    public void importExcelAsync(MultipartFile file, ReadListener<T> readListener) throws IOException {
        validateFile(file);
        try (InputStream inputStream = file.getInputStream()) {
            EasyExcel.read(inputStream, clazz, readListener).sheet().doRead();
        }
    }

    /**
     * 文件校验公共方法（防御性编程）
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        // 1. 校验文件大小
        if (file.getSize() > BizConstant.MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小不能超过 " + (BizConstant.MAX_FILE_SIZE / 1024 / 1024) + "MB");
        }
        // 2. 校验文件后缀
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        boolean isAllowed = false;
        for (String allowedExt : BizConstant.ALLOWED_EXTENSIONS) {
            if (allowedExt.equals(extension)) {
                isAllowed = true;
                break;
            }
        }
        if (!isAllowed) {
            throw new IllegalArgumentException("仅支持上传 .xlsx 或 .xls 格式的 Excel 文件");
        }
    }

    /**
     * 统一设置下载响应头（提取公共逻辑，解决中文乱码）
     */
    private void setResponseHeader(HttpServletResponse response, String fileName) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
    }

    /**
     * 函数式接口：定义分页获取数据的规范
     */
    @FunctionalInterface
    public interface PageDataProvider<E> {
        List<E> getPageData(int pageNum, int pageSize);
    }
}
