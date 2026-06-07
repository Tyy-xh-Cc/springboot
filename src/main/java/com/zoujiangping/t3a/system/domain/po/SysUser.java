package com.zoujiangping.t3a.system.domain.po;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zoujiangping.t3a.auth.spi.IAuthSysUser;
import com.zoujiangping.t3a.common.serializer.PasswordSerializer;
import com.zoujiangping.t3a.system.domain.vo.MenuTreeVO;
import com.zoujiangping.t3a.common.base.BaseEntity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor // 必须有，MP 和 Jackson 反序列化需要
@AllArgsConstructor // 方便手动 new
@SuperBuilder // 支持父类字段构建
@TableName("sys_user")
public class SysUser extends BaseEntity implements  IAuthSysUser, Serializable {
   @TableId(value = "id", type = IdType.AUTO)
   private Long id;

   // 思考：怎么让检查生效？
   @NotBlank(message = "用户名不能为空")
   @Pattern(
           regexp = "^[a-zA-Z0-9_\\u4e00-\\u9fa5]{2,20}$",
           message = "用户名只能包含字母、数字、下划线或中文，长度为2-20位"
   )
   private String username;

   @NotBlank(message = "邮箱不能为空")
   @Email(message = "邮箱格式不正确")
   private String email;

   @NotBlank(message = "密码不能为空")
   @Size(min = 8, max = 32, message = "密码长度必须为8-32位")
   @JsonSerialize(using = PasswordSerializer.class)
   private String password;

   @JsonProperty("is_enabled")  // JACKSON 指定 JSON 字段名
   @TableField("is_enabled")
   private Boolean isEnabled;

   @JSONField(name = "is_deleted") // JPA  指定 JSON 字段名
   @TableField("is_deleted")
   private Boolean deleted;

    // 用户的角色列表 (对应 sys_role.role_code)
    @TableField(exist = false)
    private List<String> roles;

   // 用户的权限列表 (对应 sys_menu.perms)
    @TableField(exist = false)
    private List<String> permissions;

    // 用户的菜单树 (对应前端路由)
    @TableField(exist = false)
    private List<MenuTreeVO> menus;


    public static SysUser of(Long id, String username, String email, String password, Boolean isEnabled, Boolean deleted, String remark) {
        return SysUser.builder()
                .id(id)
                .username(username)
                .email(email)
                .password(password)
                .isEnabled(isEnabled)
                .deleted(deleted)
                .remark(remark)
                .build();
    }
}

