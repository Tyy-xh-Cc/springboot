package com.zoujiangping.t3a.common.config;

import lombok.Data;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;

import java.util.ArrayList;
import java.util.List;

/**
 * Screw 文档生成动态配置类
 * - 支持 YAML 动态扩展白名单表
 * - 提供默认核心表保护机制
 */
@Configuration
@ConfigurationProperties(prefix = "spring.screw.doc")
@Data
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class ScrewDocConfig {

    // 核心业务表（强制生成）
    private static final List<String> DEFAULT_CORE_TABLES = List.of("sys_user");

    // 动态扩展白名单表（YAML 配置）
    private List<String> includeTables = new ArrayList<>();

    // 忽略表名列表
    private List<String> ignoreTables = new ArrayList<>();

    // 忽略表前缀列表
    private List<String> ignoreTablePrefix = new ArrayList<>();

    // 忽略表后缀列表
    private List<String> ignoreTableSuffix = new ArrayList<>();

    // Doc 输出路径
    private String outputDir;

    // 文件名称不带后缀 不带 .html
    private String fileName;

    // 是否每次生成带时间戳（避免覆盖）
    // @JsonProperty("is-use-timestamp")  // 显式强制指定配置键名，在@ConfigurationProperties下无效
    private  boolean isUseTimestamp = false;

    // 版本号
    private String version;

    // 文档描述
    private String description;

    public List<String> getDefaultCoreTables() {
        return DEFAULT_CORE_TABLES;
    }

    // 底层实现是isUserTimestamp,不是getIsUserTimestamp()
    //public boolean isUseTimestamp() {
    //    return isUseTimestamp;
    //}
    // 底层实现是 setUseTimestamp,不是setIsUserTimestamp() ,所以必须手动指定，不然取不到值
    public void setIsUseTimestamp(boolean isUseTimestamp) {
        this.isUseTimestamp = isUseTimestamp;
    }
}
