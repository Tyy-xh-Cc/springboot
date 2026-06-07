package com.zoujiangping.t3a.system.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.zoujiangping.t3a.common.convertor.EnabledStatusConverter;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SysUserImportExcelDTO {
    @ExcelProperty(value = "用户名", index = 0)
    private String username;

    @ExcelProperty(value = "邮箱", index = 1)
    private String email;

    @ExcelProperty(value = "明文密码", index = 2)
    private String password;

    @ExcelProperty(value = "是否启用", index = 3, converter = EnabledStatusConverter.class)
    private Boolean isEnabled;

    @ExcelProperty(value = "备注", index = 4)
    private String remark;
}
