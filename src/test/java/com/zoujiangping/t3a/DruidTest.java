package com.zoujiangping.t3a;

import com.alibaba.druid.filter.config.ConfigTools;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

@SpringBootTest
public class DruidTest {

    /**
     * 1. 生成密钥对
     * 运行后请复制控制台输出的 PublicKey 和 PrivateKey
     */
    @Test
    void testRsa() throws NoSuchAlgorithmException, NoSuchProviderException {
        String[] keyPair = ConfigTools.genKeyPair(512);
        System.out.println("PrivateKey: " + keyPair[0]);
        System.out.println("PublicKey: " + keyPair[1]);
    }

    /**
     * 2. 加密方法
     * 注意：必须使用 testRsa 生成的 PrivateKey 进行加密
     */
    @Test
    void testEncrypt() throws Exception {
        // 必须填 testRsa 刚刚生成的 PrivateKey，而不是 PublicKey
        String privateKey = "MIIBVAIBADANBgkqhkiG9w0BAQEFAASCAT4wggE6AgEAAkEA0xrwTUCSPYpcTlQ5Lq+sXg/YhP0V8U8AasKx4IVMtD9xgOKsdBUPceFcElNpt/U29Dh7DcqbA6Z8d4XjeBARkQIDAQABAkAMKCgsGbamObtbtSbTGwGfC9RvIaQ3qJIUg9RioqiGdWlHVKlyu/GM8/U4DmbvwA/BLZCEBvFpWEuauOltIPzhAiEA9rd4h4o61fzdhNrNAaOzrDON4a1C6r7AGvyz7lJnuXECIQDbDG+kDKCr3sn+iGBIE+rAWlRdIMnLX6qlXGE0Bz7KIQIgSQVSeiNSeKVH1xt/U73k3tG/a40BYkMkzpf+lUn0gzECICUnWthMfAQq6cAOiaYwGqU9rQmOwiuIsn0Ryjr076WBAiEAldnv9SrmDkQa6hghCUmot1v68G7Up+73Ph85vjhUw/g==";
        String plainPassword = "Administrator"; // 明文密码
        // 使用私钥加密
        String encryptedPwd = ConfigTools.encrypt(privateKey, plainPassword);

        System.out.println("明文密码: " + plainPassword);
        System.out.println("加密密码: " + encryptedPwd);
        System.out.println("--------------------------------");
        System.out.println("请把上面的【加密密码】填到 application.yml 的 password 字段");
        System.out.println("请把【PublicKey】填到 application.yml 的 druid.publicKey 字段");
    }

    /**
     * 3. 解密验证
     * 用于验证上面的加密是否成功
     */
    @Test
    void testDecrypt() throws Exception {
        String publicKey = "MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBANMa8E1Akj2KXE5UOS6vrF4P2IT9FfFPAGrCseCFTLQ/cYDirHQVD3HhXBJTabf1NvQ4ew3KmwOmfHeF43gQEZECAwEAAQ==";
        String encryptedPwd = "b1hHitVU7TBzlcIFfDzwCQ+oCWMDtc/Z+vol5wHYqijDi2pr3qrBjP5cMNIE2A3t38kvN0V8r3dPE9H8Mm6wXw==";
        String decryptedPwd = ConfigTools.decrypt(publicKey, encryptedPwd);
        System.out.println("Decrypted Password: " + decryptedPwd);
    }
}
