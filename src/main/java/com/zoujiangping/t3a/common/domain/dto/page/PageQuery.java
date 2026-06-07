package com.zoujiangping.t3a.common.domain.dto.page;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

// 分页查询实体
@Data
public class PageQuery {
    // 页码
    private Integer currentPage = 1;
    // 每页条数
    private Integer pageSize = 10;
    // 排序字段
    private String sortBy;
    // 是否升序
    private Boolean isAsc = true;

    public <T> Page<T> toMpPage(OrderItem... items){
        // 1.分页条件
        Page<T> page = Page.of(currentPage, pageSize);
        // 2.排序条件
        if(StringUtils.isNotBlank(sortBy)){
            // 不为空
            page.addOrder(isAsc?OrderItem.asc(sortBy):OrderItem.desc(sortBy));
        }else if(items!=null && items.length>0){
            // 为空，默认排序
            page.addOrder(items);
        }
        return page;
    }

    public <T> Page<T> toMpPageDefaultSortByCreateTimeAsc(){
        return toMpPage(OrderItem.asc("create_time"));
    }
}
