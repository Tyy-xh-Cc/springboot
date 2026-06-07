package com.zoujiangping.t3a;

import cn.hutool.crypto.asymmetric.RSA;
import com.zoujiangping.t3a.common.util.DecryptUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class DecryptTest {
    @Test
    void testDecrypt(){
        // 后端生成的私钥，用于解密
        String privateKey = "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAJ0YoTGDs/pWW0fpoXlrijEk5KobLYIbzxu3+rzPaP5x/vJwTm3n4B6Nb7Dffh8o++0HPIuZsDvoslnUMvBqLz7FAudp92r4JP1lOQdk/szIDXHaVWBwrQ50eVi2TGwLCGtjNblpwu3Q6VSZFkwXgJmOXkSS0UqMIYA9JB1ZcnOPAgMBAAECgYACgWkKan8ln3lz5pmrW1PveJ8+XUu7E+ckqrmY8yYYKv5GScIYRfhrmoSvE9r8b27zPRKVBQQE0Vy+tg57iiAS6XjLRaLJxjAAZa6w/IRT+YT8BregCbg2j0/d8rz2Pe15AIeZ+9IhmXckuAmT7cPrk3fCMao0JS7WprtxJh9UbQJBAMCBDfATS23yhUYdo22zOHXCnnPOM99LNgrkXWZxDY2fYXG3b7zfFg2xypsopI+on+MQg0kEcKz6yWO2WgGQbAMCQQDQ6cAKm6AZznJB9WsSrUXNiknIDUOh3lqe1JHA68uh6fh2bnesDFBEUiF/VcXvYwB9udz0jMOlt7kxvihHG3KFAkEAu/FDmlA8JGvSklH9bOy9Aruv14BKRIc5jAjI52sYwFwK1uswvEVRUq1yEWnswBTxhM5qXq9nEnsGg8NUvJIz4QJBAKxy57VZ9XSX97T+st397grWxkS+vj9V3pQRgCcx/SuwiQqp8Vsx5ugeq8wCr5sFrBgcXon30GBxIgwvnevkekkCQBXwpREDR2CC45Ba1/kuMblgpsf8Qc9ljj7J6vQx+7iK0YNBhRZVNhdtuMM4fTLhCDtcYCKrkhdw2GJwl4zE16Q=";
        String encryptedAesKey = "l41fSkNAPquZcbWoMvF+J8X3jUwBwKFXQ7iKMSYrOQ+/5pCWS1iT/KqYayoQNXd+LxdlAX4FTIJtYBBGIlAjcd1s4yGeX2QzoTRdtfLD8Q4XKgtkG2iJdcAod2gbovr7NDHauymC2NRwQTr4mLoJnWIG9t5sfkFuOQ8oTwr5lL4=";
        // String RAW_IV = "0102030405060708";
        String Base64_IV="MDEwMjAzMDQwNTA2MDcwOA==";
        String encryptedData = "ZO0x3ygJsfAeFEXOHiZm4INOCIS7k4EPgmSCuCl5b78eZgTp2V6R+PVvqo1ViD2k";

        try {
            String jsonStr = DecryptUtil.decrypt(privateKey, encryptedAesKey, Base64_IV, encryptedData);
            System.out.println("解密后的业务明文: " + jsonStr);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testRsa(){
        // 实例化 RSA，Hutool 会自动随机生成 1024 位的公钥和私钥
        RSA rsa = new RSA();

        // 获取 Base64 编码后的私钥（后端自己留着解密/签名）
        String privateKey = rsa.getPrivateKeyBase64();
        // 获取 Base64 编码后的公钥（发给前端加密/验签）
        String publicKey = rsa.getPublicKeyBase64();

        System.out.println("私钥: " + privateKey);
        System.out.println("公钥: " + publicKey);
    }
}
