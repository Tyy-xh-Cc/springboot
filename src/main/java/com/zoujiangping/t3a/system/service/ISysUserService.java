package com.zoujiangping.t3a.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zoujiangping.t3a.common.domain.dto.page.PageDTO;
import com.zoujiangping.t3a.system.domain.po.SysUser;
import com.zoujiangping.t3a.system.domain.dto.SysUserExportExcelDTO;
import com.zoujiangping.t3a.system.domain.dto.SysUserImportExcelDTO;
import com.zoujiangping.t3a.system.domain.SysUserQuery;

import java.util.List;

public interface ISysUserService  extends IService<SysUser> {

    boolean isExistsByUsername( String username);
    boolean isExistsByEmail( String email);
    SysUser register(SysUser sysUser);
    //void register(SysUser sysUser);
    SysUser selectSysUserById(Long id);
    SysUser selectSysUserByUserName(String username);

    List<SysUser> selectSysUserList(SysUserQuery sysUser);
    PageDTO<SysUser> selectSysUserListPage(SysUserQuery sysUserQuery);

    Integer updateSysUserById(Long id,SysUser sysUser);

    Integer deleteSysUserById(Long id);

    // 获取用于导出的用户数据列表
    List<SysUserExportExcelDTO> getExportUserList(SysUserQuery query);

    // 批量导入并保存用户
    void batchImportUsers(List<SysUserImportExcelDTO> userList);

    // 批量删除用户
    void batchDeleteUsers(List<Long> ids);

    // 批量保存用户（被通用监听器按批次调用）
    void batchSaveUsers(List<SysUser> userList);

    /**
     * 根据查询条件统计需要导出的总记录数
     */
    long countExportUsers(SysUserQuery query);

    /**
     * 根据查询条件和分页参数，获取当前页的导出数据
     */
    List<SysUserExportExcelDTO> getExportUserListByPage(SysUserQuery query, int pageNum, int size);
}
