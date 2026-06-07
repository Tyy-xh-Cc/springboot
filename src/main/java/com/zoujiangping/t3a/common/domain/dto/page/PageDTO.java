package com.zoujiangping.t3a.common.domain.dto.page;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

// 分页结果集
@Data
// 开启链式调用
@Accessors(chain=true)
@NoArgsConstructor
public class PageDTO<T> {
    // 总条数
    private Long total;
    // 总页数
    private Long  pages;
    // 当前页
    private Long  currentPage;
    // 每页条数
    private Long  pageSize;
    // 分页数据信息
    private List<T> list;

    public static <PO,VO> PageDTO<VO> of(Page<PO> p, Class<VO> clazz){
        PageDTO<VO> dto = new PageDTO<>();
        dto.setTotal(p.getTotal());
        dto.setPages(p.getPages());
        dto.setCurrentPage(p.getCurrent());
        dto.setPageSize(p.getSize());

        List<PO> records = p.getRecords();
        if (CollUtil.isEmpty(records)) {
            dto.setList(Collections.emptyList());
            return dto;
        }

        // 注意字段名要一样
        dto.setList(BeanUtil.copyToList(records, clazz));
        return dto;
    }

    // 优化DTO与VO 字段不一致拷贝问题
    public static <PO,VO> PageDTO<VO> of(Page<PO> p,  Function<PO,VO> convertor){
        PageDTO<VO> dto = new PageDTO<>();
        dto.setTotal(p.getTotal());
        dto.setPages(p.getPages());
        dto.setCurrentPage(p.getCurrent());
        dto.setPageSize(p.getSize());

        // stream 流处理空集合且是安全的
        dto.setList(p.getRecords().stream()
                .map(convertor)
                // JDK 16+ 可以直接使用.toList()
                .collect(Collectors.toList()));
        return dto;
    }
}
