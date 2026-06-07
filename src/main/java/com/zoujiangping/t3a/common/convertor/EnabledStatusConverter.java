package com.zoujiangping.t3a.common.convertor;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

public class EnabledStatusConverter implements Converter<Boolean> {

    // 指定 Java 端的数据类型
    @Override
    public Class<?> supportJavaTypeKey() {
        return Boolean.class;
    }

    // 指定 Excel 端的数据类型（这里转为字符串）
    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    // 【导出逻辑】Java 的 Boolean -> Excel 的中文
    @Override
    public WriteCellData<?> convertToExcelData(Boolean value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) {
        if (value != null && value) {
            return new WriteCellData<>("启用");
        } else {
            return new WriteCellData<>("禁用");
        }
    }

    // 【导入逻辑】Excel 的中文 -> Java 的 Boolean
    @Override
    public Boolean convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) {
        String value = cellData.getStringValue();
        // 只有读到“启用”才返回 true
        return "启用".equals(value);
    }
}
