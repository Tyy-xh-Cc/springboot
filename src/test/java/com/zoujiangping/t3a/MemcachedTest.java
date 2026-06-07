package com.zoujiangping.t3a;

import com.zoujiangping.t3a.common.util.MemcachedUtil;
import com.zoujiangping.t3a.system.domain.po.SysUser;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class MemcachedTest {

    @Test
    void testMemcached() throws InterruptedException {
        // 1. 初始化连接 (请替换为你真实的 Memcached 地址)
        MemcachedUtil.init("192.168.125.66", 11211);

        // 2. 测试同步存入与获取 (自动序列化与压缩)
        String testKey = "sys_user:profile:9527";
        SysUser sysUser = SysUser.of(9527L,
                "6666",
                "666@qq.com",
                "12345678",
                true,
                false,
                "6666");

        MemcachedUtil.set(testKey, sysUser, 3*60);
        System.out.println("存入成功！");

        // 3. 测试泛型获取与二级缓存
        SysUser cachedUser = MemcachedUtil.get(testKey, SysUser.class);
        System.out.println("从缓存获取到的用户: " + cachedUser);

        // 再次获取，此时会命中本地 Caffeine 缓存（控制台可以看到 debug 日志）
        SysUser localUser = MemcachedUtil.get(testKey, SysUser.class);
        System.out.println("命中本地二级缓存: " + localUser);

        // 4. 测试异步操作
        MemcachedUtil.setAsync("async:key", "异步数据", 30)
                .thenAccept(success -> System.out.println("异步存入结果: " + success));

        // 等待异步任务执行完毕
        Thread.sleep(2000);

        // 5. 清理资源
        MemcachedUtil.delete(testKey);
        MemcachedUtil.shutdown();
    }
}
