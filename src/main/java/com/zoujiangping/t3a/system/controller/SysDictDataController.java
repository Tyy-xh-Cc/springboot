package com.zoujiangping.t3a.system.controller;


import com.zoujiangping.t3a.common.rest.ApiResponse;
import com.zoujiangping.t3a.system.domain.po.SysDictData;
import com.zoujiangping.t3a.system.service.ISysDictDataService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/dict")
@Tag(name = "字典数据管理")
@RequiredArgsConstructor
public class SysDictDataController {

    private final ISysDictDataService dictDataService;

    /**
     * 全量字典接口
     * GET /dict/list
     * 返回格式: { "sys_enable_disable": [...], "sys_user_sex": [...] }
     */
    @GetMapping("/list")
    @Tag(name = "字典数据查询")
    public ApiResponse<Map<String, List<SysDictData>>> getAllDicts() {
        // 1. 查询所有可用数据
        List<SysDictData> list = dictDataService.listAllEnabled();

        // 2. 转换成 Map
        // key 是 dictType, value 是对应的列表
        Map<String, List<SysDictData>> dictMap = list.stream()
                .collect(Collectors.groupingBy(SysDictData::getDictType));

        return ApiResponse.success(dictMap);
    }
}
