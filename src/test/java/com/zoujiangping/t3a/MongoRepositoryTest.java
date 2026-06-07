package com.zoujiangping.t3a;

import com.zoujiangping.t3a.system.domain.po.SysUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.List;
import com.zoujiangping.t3a.system.repository.ISysUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;import org.springframework.data.domain.Sort;

@SpringBootTest
public class MongoRepositoryTest {

    @Autowired
    private ISysUserRepository sysUserRepository;

    @Test
    public void testMongoDbRepositoryCrud() {
        // 新增或修改（如果有ID就是修改，没有就是新增）
        SysUser sysUser = SysUser.of(8023L,
                "5555",
                "5555@qq.com",
                "12345678",
                true,
                false,
                "5555");
        sysUserRepository.save(sysUser);

        // 查询所有
        List<SysUser> sysUsers = sysUserRepository.findAll();
        sysUsers.forEach(System.out::println);

        // 根据ID查询
        SysUser foundSysUser = sysUserRepository.findById(8023L).orElse(null);
        System.out.println("foundSysUser:"+foundSysUser);

        // 删除
       // sysUserRepository.deleteById(8023L);

        // 统计总数
        long count = sysUserRepository.count();
        System.out.println("count : " + count);
    }


    private void initData() {
        sysUserRepository.deleteAll(); // 先清空，避免数据干扰

        sysUserRepository.save(SysUser.of(15L, "Alice", "alice@test.com", "123", true, false, "Admin"));
        sysUserRepository.save(SysUser.of(28L, "Bob", "bob@test.com", "123", true, false, "User"));
        sysUserRepository.save(SysUser.of(200L, "Charlie", "charlie@test.com", "123", false, false, "User"));
        sysUserRepository.save(SysUser.of(100L, "Charlie2", "charlie2@test.com", "123", false, false, "User"));
    }


    @Test
    public void testCustomQueries() {
        // 1. 准备数据
        initData();
        System.out.println("初始化数据完成...");

        // 2. 测试 findByUsername (精确查找)
        SysUser user = sysUserRepository.findByUsername("Alice");
        System.out.println("查找 Alice: " + (user != null ? user.getUsername() : "未找到"));

        // 3. 测试 findByAgeBetween (范围查找)
         List<SysUser> ageUsers = sysUserRepository.findByIdBetween(20L, 100L);
         ageUsers.forEach(u -> System.out.println("查找到用户: " + u.getUsername()));

        // 4. 测试 findByUsernameContainingIgnoreCase (模糊查询)
        List<SysUser> likeUsers = sysUserRepository.findByUsernameContainingIgnoreCase("li");
        System.out.println("包含 'li' 的用户 (不区分大小写):");
        likeUsers.forEach(u -> System.out.println(" -> " + u.getUsername()));

        // 5. 测试分页查询 findByDeleted
        // 查询 status = 1 (true) 的用户，第 0 页，每页 2 条，按用户名排序
        Pageable pageRequest = PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "username"));
        Page<SysUser> statusPage = sysUserRepository.findByDeleted(false, pageRequest);

        System.out.println("当前页: " + statusPage.getNumber());
        System.out.println("总页数: " + statusPage.getTotalPages());
        System.out.println("总记录数: " + statusPage.getTotalElements());
        System.out.println("当前页数据:");
        statusPage.getContent().forEach(u -> System.out.println(" -> " + u.getUsername()));
    }
}
