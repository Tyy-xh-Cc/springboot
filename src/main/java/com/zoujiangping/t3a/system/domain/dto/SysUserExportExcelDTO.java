package com.zoujiangping.t3a.system.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.zoujiangping.t3a.common.convertor.EnabledStatusConverter;
import lombok.Data;

@Data
public class SysUserExportExcelDTO {

    @ExcelProperty(value = "用户ID", index = 0)
    private Long id;

    @ExcelProperty(value = "用户名", index = 1)
    private String username;

    @ExcelProperty(value = "邮箱", index = 2)
    private String email;

    // 这里的 value 会直接作为 Excel 的表头展示
    @ExcelProperty(value = "启用/禁用", index = 3, converter = EnabledStatusConverter.class)
    private Boolean isEnabled;

    // 备注信息
    @ExcelProperty(value = "备注", index = 4)
    private String remark;

    // 密码等敏感字段，导出时通常需要隐藏，使用 @ExcelIgnore 忽略
    @ExcelIgnore
    private String password;
}
