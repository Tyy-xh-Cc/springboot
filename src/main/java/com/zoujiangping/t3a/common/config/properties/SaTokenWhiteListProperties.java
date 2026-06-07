package com.zoujiangping.t3a.common.config.properties;

import com.zoujiangping.t3a.common.constant.BizConstant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "security")
public class SaTokenWhiteListProperties {

    @Getter
    @Value("${sa-token.token-name}")
    private String sa_token_name ="Authorization";
    @Getter
    @Value("${sa-token.token-prefix}")
    private String sa_token_prefix ="Bearer ";

    /**
     * 放行路径列表
     */
    @Setter
    private List<String> excludePaths = new ArrayList<>();


    /**
     * 获取全部放行路径（默认 + 自定义）
     */
    public List<String> getExcludePaths() {
        List<String> all = new ArrayList<>(BizConstant.DEFAULT_SYSTEM_EXCLUDED);
        all.addAll(excludePaths);
        return all;
    }

}
