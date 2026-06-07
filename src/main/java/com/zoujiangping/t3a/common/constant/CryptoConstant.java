package com.zoujiangping.t3a.common.constant;


/**
 * 加解密常量
 *
 * @author 8023
 * @date 2026/3/17
 */
public class CryptoConstant {
    public static final Integer BCRYPT_PASSWORD_STRENGTH = 12;

    // 标准的 X.509 PEM 格式公钥
    public static final String RSA_PUBLIC_KEY_S = """
            -----BEGIN PUBLIC KEY-----
            MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCdGKExg7P6VltH6aF5a4oxJOSqGy2CG88bt/q8z2j+cf7ycE5t5+AejW+w334fKPvtBzyLmbA76LJZ1DLwai8+xQLnafdq+CT9ZTkHZP7MyA1x2lVgcK0OdHlYtkxsCwhrYzW5acLt0OlUmRZMF4CZjl5EktFKjCGAPSQdWXJzjwIDAQAB
            -----END PUBLIC KEY-----""";

    public static final String RSA_PRIVATE_KEY_S = "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAJ0YoTGDs/pWW0fpoXlrijEk5KobLYIbzxu3+rzPaP5x/vJwTm3n4B6Nb7Dffh8o++0HPIuZsDvoslnUMvBqLz7FAudp92r4JP1lOQdk/szIDXHaVWBwrQ50eVi2TGwLCGtjNblpwu3Q6VSZFkwXgJmOXkSS0UqMIYA9JB1ZcnOPAgMBAAECgYACgWkKan8ln3lz5pmrW1PveJ8+XUu7E+ckqrmY8yYYKv5GScIYRfhrmoSvE9r8b27zPRKVBQQE0Vy+tg57iiAS6XjLRaLJxjAAZa6w/IRT+YT8BregCbg2j0/d8rz2Pe15AIeZ+9IhmXckuAmT7cPrk3fCMao0JS7WprtxJh9UbQJBAMCBDfATS23yhUYdo22zOHXCnnPOM99LNgrkXWZxDY2fYXG3b7zfFg2xypsopI+on+MQg0kEcKz6yWO2WgGQbAMCQQDQ6cAKm6AZznJB9WsSrUXNiknIDUOh3lqe1JHA68uh6fh2bnesDFBEUiF/VcXvYwB9udz0jMOlt7kxvihHG3KFAkEAu/FDmlA8JGvSklH9bOy9Aruv14BKRIc5jAjI52sYwFwK1uswvEVRUq1yEWnswBTxhM5qXq9nEnsGg8NUvJIz4QJBAKxy57VZ9XSX97T+st397grWxkS+vj9V3pQRgCcx/SuwiQqp8Vsx5ugeq8wCr5sFrBgcXon30GBxIgwvnevkekkCQBXwpREDR2CC45Ba1/kuMblgpsf8Qc9ljj7J6vQx+7iK0YNBhRZVNhdtuMM4fTLhCDtcYCKrkhdw2GJwl4zE16Q=";
    public static final String RAW_IV = "0102030405060708";
    public static final String BASE64_IV = "MDEwMjAzMDQwNTA2MDcwOA==";
}
