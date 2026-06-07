package com.zoujiangping.t3a.common.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.*;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.mongodb.MongoTransactionManager;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.InitializingBean;

//@Configuration
//public class MongoDbConfig implements InitializingBean {
//
//    /**
//     * 1. Spring Data MongoDB 默认在把 Java 对象存入数据库时，会额外多塞一个名为 _class 的字段，用来记录这个对象的全限定类名（比如 com.example.User）。这样做是为了方便以后从数据库读取数据时，能精准地还原成对应的 Java 类型。
//     * 这个字段对业务没有任何意义，不仅占用了额外的存储空间，也让导出的 JSON 数据看起来不够干净。
//     * 去除 _class 字段
//     * 使用 @Lazy 注入现有的 Converter，避免循环依赖，并保留默认的 CustomConversions
//     */
//    @Resource
//    // MappingMongoConverter 本身的初始化可能依赖于当前的配置类，如果不加 @Lazy，Spring 在启动时会陷入“你等我、我等你”的死循环（即循环依赖报错）
//    @Lazy
//    private MappingMongoConverter mappingMongoConverter;
//
//    @Override
//    // 配置类的所有属性设置完毕后自动执行
//    public void afterPropertiesSet() {
//        // 设置 TypeMapper 为 null，从而不写入 _class 字段
//        mappingMongoConverter.setTypeMapper(new DefaultMongoTypeMapper(null));
//    }
//
//    /**
//     * 2. 注册事务管理器
//     * 注意：MongoDB 4.0+ 必须运行在副本集模式下，且 URI 中包含 replicaSet 参数
//     * 若是单机版的 MongoDB，即使加了这段代码，开启事务时也会报错。
//     */
//    @Bean
//    public MongoTransactionManager transactionManager(MongoDatabaseFactory dbFactory) {
//        return new MongoTransactionManager(dbFactory);
//    }
//}

@Configuration
// 更推荐：ApplicationContextAware 接口来获取 Converter
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class MongoDbConfig implements ApplicationContextAware {
    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    // 利用 @PostConstruct 在 Bean 初始化后执行
    @PostConstruct
    public void removeClassField() {
        MappingMongoConverter converter = applicationContext.getBean(MappingMongoConverter.class);
        converter.setTypeMapper(new DefaultMongoTypeMapper(null));
    }

    // A - Atomicity（原子性）C - Consistency（一致性）I - Isolation（隔离性）D - Durability（持久性）
    @Bean
    public MongoTransactionManager transactionManager(MongoDatabaseFactory dbFactory) {
        return new MongoTransactionManager(dbFactory);
    }
}
