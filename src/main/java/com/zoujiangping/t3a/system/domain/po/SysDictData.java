package com.zoujiangping.t3a.system.domain.po;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.zoujiangping.t3a.common.base.BaseEntity;
import lombok.Data;
import java.io.Serializable;

@Data
@TableName("sys_dict_data")
public class SysDictData extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long dictCode;
    private Integer dictSort;
    private String dictLabel;
    private String dictValue;
    // 关联键
    private String dictType;
    private String cssClass;
    // 用于 Tag 颜色
    private String listClass;
    private Integer isDefault;

    @JsonProperty("is_enabled")  // JACKSON 指定 JSON 字段名
    @TableField("is_enabled")
    private Integer isEnabled;

    @JSONField(name = "is_deleted") // JPA  指定 JSON 字段名
    @TableField("is_deleted")
    private Integer isDeleted;

}
