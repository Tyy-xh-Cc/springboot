package com.zoujiangping.t3a;

import com.zoujiangping.t3a.common.util.MongoDbUtil;
import com.zoujiangping.t3a.system.domain.po.SysUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

@SpringBootTest
public class MongoDbUtilTest {
    @Autowired
    private MongoDbUtil mongoDbUtil;

    @Test
    public void testMongoDbUtilCrud() {
        SysUser sysUser = SysUser.of(9527L,
                "6666",
                "666@qq.com",
                "12345678",
                true,
                false,
                "6666");

        // 1. 新增/保存
        mongoDbUtil.save(sysUser);

        // 2. 根据ID查询
        SysUser foundUser = mongoDbUtil.findById(9527L, SysUser.class);

        // 3. 局部更新（只改名字）
        Map<String, Object> updateMap = new HashMap<>();
        updateMap.put("username", "李四");
        mongoDbUtil.updateFirst(Collections.singletonMap("id", 9527L), updateMap, SysUser.class);

        // 4. 删除
        mongoDbUtil.deleteById(9527L, SysUser.class);

        // 5. 带条件的分页查询
        Map<String, Object> findMap = new HashMap<>();
        findMap.put("id", 9527L);
        mongoDbUtil.deleteMulti(findMap, SysUser.class);
        mongoDbUtil.save(SysUser.of(15L, "Alice", "alice@test.com", "123", true, false, "Admin"));
        mongoDbUtil.save(SysUser.of(28L, "Bob", "bob@test.com", "123", true, false, "User"));
        mongoDbUtil.save(SysUser.of(200L, "Charlie", "charlie@test.com", "123", false, false, "User"));
        mongoDbUtil.save(SysUser.of(100L, "Charlie2", "charlie2@test.com", "123", false, false, "User"));
        List<SysUser> sysUsers = searchUsers(0, 2);
        sysUsers.forEach(System.out::println);

        // 6. 批量插入
        Map<String, Object> findMaps = new HashMap<>();
        // 方法1:传入一个空的 HashMap，代表不设任何限制，删除所有
        // Map<String, Object> findMaps = new HashMap<>();
        // 方法2: 将多个 ID 放在一个 List 里，通过 $in 告诉 MongoDB：删除 id 在这个列表里的所有数据
        findMaps.put("id", Map.of("$in", Arrays.asList(15L, 28L, 200L, 100L)));
        mongoDbUtil.deleteMulti(findMaps, SysUser.class);

        List<SysUser> sysUserList = new ArrayList<>();
        sysUserList.add(SysUser.of(15L, "Alice", "alice@test.com", "123", true, false, "Admin"));
        sysUserList.add(SysUser.of(28L, "Bob", "bob@test.com", "123", true, false, "User"));
        sysUserList.add(SysUser.of(200L, "Charlie", "charlie@test.com", "123", false, false, "User"));
        sysUserList.add(SysUser.of(100L, "Charlie2", "charlie2@test.com", "123", false, false, "User"));
        importUsers(sysUserList);
    }

    // 带条件的分页查询
    public List<SysUser> searchUsers(int pageNum, int pageSize) {
        // 组装查询条件
        Map<String, Object> conditions = new HashMap<>();
        conditions.put("deleted", false);

        // 调用工具类的分页方法
        return mongoDbUtil.findByPage(conditions, pageNum, pageSize, SysUser.class);
    }

    // 批量插入
    public void importUsers(List<SysUser> userList) {
        // 直接调用工具类的批量插入，底层自动优化性能
        mongoDbUtil.insertBatch(userList, SysUser.class);
    }
}
