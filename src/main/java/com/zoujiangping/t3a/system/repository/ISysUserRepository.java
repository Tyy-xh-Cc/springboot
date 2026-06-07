package com.zoujiangping.t3a.system.repository;

import com.zoujiangping.t3a.system.domain.po.SysUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

// 泛型第一个参数是实体类，第二个是主键ID的类型
public interface ISysUserRepository extends MongoRepository<SysUser, Long> {
    // 这里甚至可以什么都不写，就已经拥有了 save, findById, findAll, delete 等基础方法！

    // 1. 根据用户名精确查找 -> 自动生成按 username 字段匹配的逻辑
    SysUser findByUsername(String username);

    // 2. 根据年龄范围查找 -> 自动生成 id >= min 且 id <= max 的查询
    List<SysUser> findByIdBetween(Long minId, Long maxId);

    // 3. 根据用户名模糊查询并忽略大小写
    List<SysUser> findByUsernameContainingIgnoreCase(String keyword);

    // 4. 甚至支持分页和排序！(Pageable& PageRequest 是 Spring Data 提供的分页对象)
    // Pageable 是一个“接口”（规范），而 PageRequest 是这个接口的“实现类”
    Page<SysUser> findByDeleted(Boolean deleted, Pageable pageable);
}
