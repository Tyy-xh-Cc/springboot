package com.zoujiangping.t3a.system.domain.dto;// SortDTO.java
import lombok.Data;

@Data
public class SortDTO {
    /**
     * 排序字段（对应数据库字段或实体属性名）
     */
    private String field;

    /**
     * 排序方式：asc 或 desc
     */
    private String order;
}
