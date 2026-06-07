package com.zoujiangping.t3a.common.util;

import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.crypto.symmetric.AES;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static cn.hutool.core.codec.Base64.decode;

/**
 * 基于 Hutool 的 RSA + AES(CBC) 混合解密工具类
 */
public class DecryptUtil {

    /**
     * 混合解密方法
     * 
     * @param privateKeyBase64 后端的 RSA 私钥 (Base64格式)
     * @param encryptedAesKey  前端传来的被RSA加密过的AES密钥 (Base64格式)
     * @param ivBase64         前端传来的AES初始化向量IV (Base64格式，CBC模式必须)
     * @param encryptedData    前端传来的被AES加密过的业务密文 (Base64格式)
     * @return 最终的业务明文 (如JSON字符串)
     */
    public static String decrypt(String privateKeyBase64, String encryptedAesKey,
            String ivBase64, String encryptedData) {
        // 1. 使用 RSA 私钥解密出真正的 AES 密钥
        RSA rsa = new RSA(privateKeyBase64, null);
        byte[] realAesKeyBytes = rsa.decrypt(encryptedAesKey, KeyType.PrivateKey);

        // 2. 准备 AES 的 IV (统一进行 Base64 解码)
        byte[] ivBytes = decode(ivBase64);

        // 3. 防御性校验：AES 严格要求 IV 必须为 16 字节
        if (ivBytes.length != 16) {
            throw new IllegalArgumentException("非法的IV长度，必须为16字节，当前长度为：" + ivBytes.length);
        }

        // 4. 使用解密出的 AES 密钥和 IV，解密真实的业务数据
        // 每次新建 AES 对象保证线程安全，PKCS5Padding 完美兼容前端的 Pkcs7
        AES aes = new AES(Mode.CBC, Padding.PKCS5Padding, realAesKeyBytes, ivBytes);
        byte[] decryptedData = aes.decrypt(encryptedData);

        return new String(decryptedData, StandardCharsets.UTF_8);
    }

    /**
     * 生成32位链路追踪ID（UUID去横线）
     */
    public static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
