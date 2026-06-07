package com.zoujiangping.t3a.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
    public class EncryptedLoginQuery {
    // AES加密后的业务密文
    @NotBlank(message = "密文值不能为空")
    private String data;
    // RSA加密后的AES密钥
    @NotBlank(message = "密钥不能为空")
    private String key;
}
