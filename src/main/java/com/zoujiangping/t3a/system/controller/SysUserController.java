package com.zoujiangping.t3a.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.zoujiangping.t3a.auth.annotation.Perm;
import com.zoujiangping.t3a.auth.annotation.Role;
import com.zoujiangping.t3a.common.exception.BizException;
import com.zoujiangping.t3a.common.listener.GenericExcelImportListener;
import com.zoujiangping.t3a.common.domain.dto.page.PageDTO;
import com.zoujiangping.t3a.common.rest.ApiCode;
import com.zoujiangping.t3a.common.rest.ApiResponse;
import com.zoujiangping.t3a.common.util.ExcelUtil;
import com.zoujiangping.t3a.common.util.RedisUtil;
import com.zoujiangping.t3a.common.constant.BizConstant;
import com.zoujiangping.t3a.system.domain.po.SysUser;
import com.zoujiangping.t3a.system.domain.dto.SysUserExportExcelDTO;
import com.zoujiangping.t3a.system.domain.dto.SysUserImportExcelDTO;
import com.zoujiangping.t3a.system.domain.SysUserQuery;
import com.zoujiangping.t3a.system.service.ISysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "用户管理")
public class SysUserController {

    private final ISysUserService sysUserService;

    @GetMapping
    //public ApiResponse<List<SysUser>> selectSysUserList(SysUserQuery  sysUser)
    //{
    //    System.out.println("--->"+sysUser);
    //    return  ApiResponse.success(sysUserService.selectSysUserList(sysUser));
    //}
    @Operation(summary = "分页查询用户")
    public ApiResponse<PageDTO<SysUser>> selectSysUserListPage(@ParameterObject SysUserQuery sysUserQuery){
        return ApiResponse.success(sysUserService.selectSysUserListPage(sysUserQuery));
    }

    @PostMapping
    @Operation(summary = "用户注册")
   // @SaCheckLogin
    @SaCheckPermission("system:user:add") // 需要拥有 system:user:add 权限才能访问
    public ApiResponse<String> register(@RequestBody @Valid SysUser sysUser) {

        // 检查用户名是否已存在
        if (sysUserService.isExistsByUsername(sysUser.getUsername())) {
            throw new BizException(ApiCode.USER_USERNAME_EXISTS);
        }

        // 检查邮箱是否已存在
        if (sysUserService.isExistsByEmail(sysUser.getEmail())) {
            throw new BizException(ApiCode.USER_EMAIL_EXISTS);
        }

        sysUserService.register(sysUser);
        return ApiResponse.success("用户："+ sysUser.getUsername() + " 注册成功！");
    }


    @PutMapping("/{id}")
    @Operation(summary = "更新用户")
    @Role(value = {"ROLE_USER", "ROLE_OPER"}, mode = SaMode.OR)
    public ApiResponse<Integer> updateSysUserById(@PathVariable("id") Long id,@RequestBody  SysUser sysUser) {
        return ApiResponse.success( sysUserService.updateSysUserById(id,sysUser));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户")
    public ApiResponse<Integer> deleteSysUserById(@PathVariable("id") Long id) {
        return ApiResponse.success( sysUserService.deleteSysUserById(id));
    }

    @DeleteMapping("/batch-delete")
    @Operation(summary = "批量删除用户")
    // 容器：一次封装，随处运行
    public ApiResponse<String>  deleteSysUserByIds(@RequestBody List<Long> ids) {
        sysUserService.batchDeleteUsers(ids);
        return ApiResponse.success("成功删除 " + ids.size() + " 条数据！" );
    }

    @PatchMapping("/{id}")
    @Operation(summary = "禁用用户")
    public ApiResponse<Integer> updateIsEnabled(@PathVariable("id") Long id, @RequestBody SysUser sysUser) {
        return ApiResponse.success(sysUserService.updateSysUserById(id,sysUser));
    }

    // 导出
    @GetMapping("/export")
    @Operation(summary = "导出用户")
    public void export(@ParameterObject SysUserQuery query, HttpServletResponse response) throws IOException {
        // 1. 直接调用 Service，获取已经转换好的 DTO 列表
        List<SysUserExportExcelDTO> list = sysUserService.getExportUserList(query);

        // 2. 使用 DTO 类作为模板（这里改成 SysUserExportExcelDTO.class）
        ExcelUtil<SysUserExportExcelDTO> util = new ExcelUtil<>(SysUserExportExcelDTO.class);

        // 3. 导出
        util.exportExcel(response, list, "用户数据");
    }

    @GetMapping("/export2")
    @Operation(summary = "导出用户（分页流式导出，防OOM）")
    public void export2(@ParameterObject SysUserQuery query, HttpServletResponse response) throws IOException {
        // 1. 先查询符合当前筛选条件的总记录数
        long totalCount = sysUserService.countExportUsers(query);

        // 2. 使用 DTO 类作为模板
        ExcelUtil<SysUserExportExcelDTO> util = new ExcelUtil<>(SysUserExportExcelDTO.class);

        // 3. 定义每页拉取的条数（建议 500-2000 条，平衡数据库压力与内存占用）
        int pageSize = 1000;

        // 4. 调用分页导出方法
        util.exportExcelWithPage(response, "用户数据", pageSize, (pageNum, size) -> {
            // 👇 这里是 Lambda 表达式实现的回调函数
            // 每次 EasyExcel 需要写下一批数据时，会自动触发这段逻辑去查库
            return sysUserService.getExportUserListByPage(query, pageNum, size);
        });
    }

    // 下载导入模板
    @GetMapping("/importTemplate")
    @Operation(summary = "导入模板")
    public void importTemplate(HttpServletResponse response) throws IOException {
        // 模板下载
        ExcelUtil<SysUserImportExcelDTO> util = new ExcelUtil<>(SysUserImportExcelDTO.class);

        // 构造一行示例数据，指导用户填写
        SysUserImportExcelDTO exampleData = new SysUserImportExcelDTO();
        exampleData.setUsername("张三");
        exampleData.setPassword("123456");
        exampleData.setEmail("zhangsan@example.com");
        // 假设你的转换器能处理 Boolean 转 "启用/禁用"
        exampleData.setIsEnabled(true);
        exampleData.setRemark("这里是备注示例");

        util.importTemplateExcel(response, "用户数据",exampleData);
    }

    // 导入
    @PostMapping("/import")
    @Operation(summary = "导入用户")
    public ApiResponse<String> importData(@RequestParam("file") MultipartFile file) throws Exception {
        // 1. 使用带有 @ExcelProperty 注解的 DTO 类来解析 Excel
        ExcelUtil<SysUserImportExcelDTO> util = new ExcelUtil<>(SysUserImportExcelDTO.class);
        List<SysUserImportExcelDTO> dtoList = util.importExcel(file);

        // 2. 将 DTO 列表传给 Service 层处理（Service 层负责 DTO 转 Entity 并批量保存）
        sysUserService.batchImportUsers(dtoList);
        return ApiResponse.success("成功导入 " + dtoList.size() + " 条数据！");
    }

    @PostMapping("/import2")
    @Operation(summary = "导入用户")
    public ApiResponse<Map<String, Object>> importData2(@RequestParam("file") MultipartFile file) throws IOException {
        // 1. 实例化通用监听器
        GenericExcelImportListener<SysUserImportExcelDTO> listener = new GenericExcelImportListener<>(
                dto -> {
                    SysUser user = new SysUser();
                    BeanUtils.copyProperties(dto, user);
                    user.setId(null);
                    user.setPassword("123456"); // 强制设置默认密码
                    user.setIsEnabled(true);    // 设置默认启用状态
                    return user;
                },
                userList -> sysUserService.batchSaveUsers((List<SysUser>) userList)
        );

        // 2. 使用 ExcelUtil 流式读取
        ExcelUtil<SysUserImportExcelDTO> util = new ExcelUtil<>(SysUserImportExcelDTO.class);
        util.importExcelAsync(file, listener);

        // 3. 组装返回结果
        int totalCount = listener.getProcessedCount();
        List<String> failureMsgs = listener.getFailureMsgs();
        int failCount = failureMsgs.size();
        int successCount = totalCount - failCount;

        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", totalCount);
        result.put("successCount", successCount);
        result.put("failCount", failCount);

        // 提取前 5 条具体的失败原因返回给前端展示
        if (!failureMsgs.isEmpty()) {
            result.put("errorDetails", failureMsgs.stream().limit(5).collect(Collectors.toList()));
        }

        // 4. 统一返回结构，根据是否有失败数据动态生成提示语
        String message;
        if (failCount > 0) {
            // 部分成功的情况
            message = String.format("导入完成！共 %d 条，成功 %d 条，失败 %d 条。", totalCount, successCount, failCount);
            log.warn("用户导入部分失败: {}", result);
        } else {
            // 全部成功的情况
            message = String.format("恭喜！%d 条数据全部导入成功！", successCount);
            log.info("用户导入全部成功: {}", successCount);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("message", message);
        data.put("result", result);

        // 无论是否部分失败，都返回 success 状态码，前端根据 result.failCount 判断是否需要展示错误详情
        return ApiResponse.success(data);
    }

}
