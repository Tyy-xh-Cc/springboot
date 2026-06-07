package com.zoujiangping.t3a.system.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zoujiangping.t3a.common.base.BaseEntity;
import lombok.Data;
import java.io.Serializable;


@Data
@TableName("sys_dict_type")
public class SysDictType extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO) // 自增主键
    private Long dictId;
    private String dictName;
    private String dictType;
}
