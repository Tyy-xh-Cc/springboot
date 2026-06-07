// 新建文件：src/main/java/com/zoujiangping/t3a/common/serializer/PasswordSerializer.java
package com.zoujiangping.t3a.common.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * 密码序列化器：将密码字段序列化为 ***
 */
public class PasswordSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        // 无论密码是什么，都返回 ***
        gen.writeString("***");
    }
}
