package com.zoujiangping.t3a.system.service.impl;

import com.alicp.jetcache.anno.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zoujiangping.t3a.common.annotation.Log;
import com.zoujiangping.t3a.common.constant.BizType;
import com.zoujiangping.t3a.common.exception.BizException;
import com.zoujiangping.t3a.common.domain.dto.page.PageDTO;
import com.zoujiangping.t3a.common.rest.ApiCode;
import com.zoujiangping.t3a.common.util.TreeUtil;
import com.zoujiangping.t3a.system.domain.dto.SortDTO;
import com.zoujiangping.t3a.system.domain.po.SysUser;
import com.zoujiangping.t3a.system.domain.dto.SysUserExportExcelDTO;
import com.zoujiangping.t3a.system.domain.dto.SysUserImportExcelDTO;
import com.zoujiangping.t3a.system.domain.SysUserQuery;
import com.zoujiangping.t3a.system.domain.vo.MenuTreeVO;
import com.zoujiangping.t3a.system.mapper.ISysUserMapper;
import com.zoujiangping.t3a.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CachePut;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

// Service只管具体的业务校验（查库去重）和数据库交互。
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<ISysUserMapper, SysUser> implements ISysUserService {

    private final ISysUserMapper sysUserMapper;
    // Spring 自带的发布者
    private final ApplicationEventPublisher eventPublisher;
    // Spring Security 自带密码加密器
    private final PasswordEncoder passwordEncoder;

    @Override
    public boolean isExistsByUsername(String username) {
        // 方式1:硬编码
        return sysUserMapper.exists(new QueryWrapper<SysUser>().eq("username", username));
    }

    @Override
    public boolean isExistsByEmail(String email) { // Lambda 表达式（更安全，避免字段名写错）
        return sysUserMapper.exists(new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, email));
    }

    // 根据用户名去数据库查询用户信息
    @Override
    public SysUser selectSysUserByUserName(String username) {
        return sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username));
    }

    // @Override
    //// 插入新用户，并将新产生的 User 对象直接放入缓存
    //// key = "#result.id" 表示使用方法返回值(result)里的 id 作为缓存键
    // @CachePut(value = "sysUser", key = "#result.id",condition = "#result != null
    // and #result.id != null")
    // public SysUser register(@Valid SysUser sysUser) {
    // // 假设 insert 之后，数据库回填了自增的主键 ID 到 sysUser 对象中
    // sysUserMapper.insert(sysUser);
    // // 必须返回带有ID的对象，供 @CachePut 提取 key
    // return sysUser;
    // }
    //
    //
    // @Override
    //// 保持默认，成功才清
    // @CacheEvict(value = "sysUser", key = "#id", beforeInvocation = false)
    // public Integer updateSysUserById(Integer id, SysUser sysUser) {
    // sysUser.setId(id.longValue());
    // int rows = sysUserMapper.updateById(sysUser);
    // // 如果没有更新任何行（比如ID不存在），建议主动清理一次缓存，防止有残留的旧缓存
    // if (rows == 0) {
    // // 这里可以通过注入 CacheManager 手动 evict，或者依赖下次查询穿透
    // // 简单场景下，保持现状即可，因为数据库里本来就没有这条数据
    // }
    // 加个打印，方便观察
    // System.out.println(">>> 正在查询数据库，ID = " + id);
    // return sysUserMapper.selectById(id);
    // }

    // return rows;
    // }

    // @Override
    // @Cacheable(value = "sysUser", key = "#id")
    // public SysUser getSysUserById(Long id) {
    ///// 二级缓存 spring cache +redis +caffeine.
    // @Override
    // @Cacheable(value = "sysUser", key = "#id")
    // public SysUser selectSysUserById(Long id) {
    // // 加个打印，方便观察
    // System.out.println(">>> 正在查询数据库，ID = " + id);
    // return sysUserMapper.selectById(id);
    // }
    //
    //// 如果注册方法内部没有复杂的后续逻辑（比如发送短信、发邮件等容易报错的操作），直接使用带返回值的 @CachePut 就完全足够了。
    //// 1. 正常执行业务逻辑，不加 @CachePut
    // @Transactional
    // @Override
    // public void register(SysUser sysUser) {
    // sysUserMapper.insert(sysUser);
    // // 数据库插完后，发布一个“用户已注册”的事件
    // // 注意：此时缓存还没更新，要等事务真正提交成功后，监听器才会行动
    // eventPublisher.publishEvent(new SysUserRegisteredEvent(this, sysUser));
    // }
    //
    //// 2. 监听事务提交成功的事件，再安全地更新缓存
    //// @CachePut 是 Spring 的切面技术,触发器
    /// **
    // * 整个流程是这样的：
    // * 事件触发：register 方法发布事件。
    // * 事务检查：Spring 发现 handleUserRegistered 标了 AFTER_COMMIT，于是等待事务结束。
    // * 事务提交：数据库成功写入。
    // * 方法执行：Spring 调用你的 handleUserRegistered 方法。
    // * 缓存更新：
    // * 方法返回 event.getSysUser()。
    // * @CachePut 拦截到返回值。
    // * 自动执行：redisTemplate.opsForValue().set("sysUser:" + id, sysUser)。
    // */
    // @Override
    // @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    // @CachePut(value = "sysUser", key = "#event.sysUser.id")
    // public SysUser handleUserRegistered(SysUserRegisteredEvent event) {
    // // 这里的返回值会被 @CachePut 拦截并自动存入缓存
    // return event.getSysUser();
    // }
    //
    //// 1. 正常的更新业务逻辑
    // @Transactional
    // @Override
    // public Integer updateSysUserById(Integer id, SysUser sysUser) {
    // sysUser.setId(id.longValue());
    // int rows = sysUserMapper.updateById(sysUser);
    //
    // // 数据库更新成功后，发布一个“用户已更新”的事件
    // if (rows > 0) {
    // eventPublisher.publishEvent(new SysUserUpdatedEvent(this, sysUser));
    // }
    // return rows;
    // }
    //
    //// 2. 监听事务提交成功的事件，再安全地清除缓存
    // @Override
    // @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)

    /// / @CacheEvict 是 Spring 的切面技术,触发器
    /// / Spring 会先执行“清除缓存”的逻辑,然后才允许进入你的方法体。
    // @CacheEvict(value = "sysUser", key = "#event.sysUser.id")
    // public void handleUserUpdated(SysUserUpdatedEvent event) {
    // // 只有当 updateSysUserById 方法的事务彻底成功后，这里才会执行！
    // // 完美避开了“数据库回滚但缓存已被误删”的坑
    // }

    // @Cached：表示这个方法的结果要被缓存
    // name = "userCache:"：缓存的 Key 前缀
    // expire = 3600：过期时间 (秒)
    // localExpire = 600：本地缓存过期时间 (秒)
    // cacheType = CacheType.BOTH：核心！表示同时写入本地(Caffeine)和远程(Redis)
    // 1. 查询用户：原生支持二级缓存、TTL 和 缓存穿透保护
    @Override
    @Cached(name = "sysUser:", key = "#id", expire = 3600, localExpire = 600, cacheType = CacheType.BOTH)
    @CachePenetrationProtect // 当缓存未命中时，同一JVM内同一个key只有一个线程去加载，其他线程等待结果，防止缓存击穿
    public SysUser selectSysUserById(Long id) {
        // 只需要写业务逻辑，不需要写任何缓存代码！
        // JetCache 会在运行时自动拦截这个方法：
        // 1. 先查本地 Caffeine -> 命中直接返回
        // 2. 本地没命中 -> 查 Redis -> 命中写入本地并返回
        // 3. 都没命中 -> 执行下面的代码查库 -> 自动写入 Redis 和 本地
        System.out.println("【查询数据库】: " + id);
        return sysUserMapper.selectById(id);
    }

    // 2. 注册用户：直接使用 @CachePut，无需事件监听
    @Log(oper = "新增用户", module = "用户管理", bizType = BizType.INSERT)
    @Override
    @Transactional
    // 方法执行成功后，自动将返回值放入缓存
    @CachePut(value = "sysUser:", key = "#result.id")
    public SysUser register(SysUser sysUser) {
        // 加密密码
        String rawPassword = sysUser.getPassword();
        String encodedPassword = passwordEncoder.encode(rawPassword);
        sysUser.setPassword(encodedPassword);

        sysUserMapper.insert(sysUser);
        // 如果有发送邮件等后续逻辑，依然可以在这里写
        // eventPublisher.publishEvent(...);
        // 必须返回对象，以便 @CachePut 存入缓存
        return sysUser;
    }

    // 3. 更新用户：直接使用 @CacheUpdate，精准更新缓存字段
    @Log(oper = "修改用户", module = "用户管理", bizType = BizType.UPDATE)
    @Override
    @Transactional
    @CacheUpdate(name = "sysUser:", key = "#id", value = "#sysUser") // 自动更新指定key的缓存值
    public Integer updateSysUserById(Long id, SysUser sysUser) {
        sysUser.setId(id);
        int rows = sysUserMapper.updateById(sysUser);
        return rows;
    }

    // 4. 删除用户：直接使用 @CacheInvalidate，自动清除缓存
    @Log(oper = "删除用户", module = "用户管理", bizType = BizType.DELETE)
    @Override
    @Transactional
    @CacheInvalidate(name = "sysUser:", key = "#id") // 自动删除指定key的缓存
    public Integer deleteSysUserById(Long id) {
        return sysUserMapper.deleteById(id);
    }

    // 批量删除用户
    @Log(oper = "批量删除用户", module = "用户管理", bizType = BizType.DELETE)
    @Override
    public void batchDeleteUsers(List<Long> ids) {
        this.batchDeleteUsers(ids);
    }

    @Override
    public List<SysUser> selectSysUserList(SysUserQuery sysUser) {
        // 1. 创建 LambdaQueryWrapper，泛型指定为实体类 SysUser
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();

        // 2. 动态拼接查询条件（利用 StringUtils 或原生判空，避免传入 null 导致查询异常）
        wrapper
                // 假设 SysUserQuery 中有 username 字段，实现模糊查询
                .like(StringUtils.isNotBlank(sysUser.getUsername()), SysUser::getUsername, sysUser.getUsername())
                // 假设 SysUserQuery 中有 email 字段，实现精准匹配查询
                .eq(StringUtils.isNotBlank(sysUser.getEmail()), SysUser::getEmail, sysUser.getEmail())
                // 假设 SysUserQuery 中有 isEnabled 字段，实现精确匹配 注意！！！
                .eq(sysUser.getIsEnabled() != null, SysUser::getIsEnabled, sysUser.getIsEnabled())
                // 假设 SysUserQuery 中有 deleted 字段，实现精确匹配
                .eq(sysUser.getDeleted() != null, SysUser::getDeleted, sysUser.getDeleted())
                // 按创建时间倒序排列
                .orderByDesc(SysUser::getCreateTime);

        // 3. 传入 wrapper 执行查询
        return sysUserMapper.selectList(wrapper);
    }

    @Override
    public PageDTO<SysUser> selectSysUserListPage(SysUserQuery sysUserQuery) {
        // 1. 构建基础查询条件 (保持不变)
        String username = sysUserQuery.getUsername();
        String email = sysUserQuery.getEmail();
        Boolean isEnabled = sysUserQuery.getIsEnabled();
        Boolean isDeleted = sysUserQuery.getDeleted();
        LocalDateTime startTime = sysUserQuery.getStartTime();
        LocalDateTime endTime = sysUserQuery.getEndTime();
        Long id = sysUserQuery.getId();

        // 2. 分页条件：这里不再指定默认排序，或者仅设置一个兜底排序
        // 如果你的 PageQuery 里有 toMpPage() 方法（不带默认排序），最好用那个。
        // 如果没有，可以用 new Page<>(current, size)。
        Page<SysUser> page = sysUserQuery.toMpPage(null);

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(StringUtils.isNotBlank(username), SysUser::getUsername, username)
                .eq(StringUtils.isNotBlank(email), SysUser::getEmail, email)
                .eq(isEnabled != null, SysUser::getIsEnabled, isEnabled)
                .eq(isDeleted != null, SysUser::getDeleted, isDeleted);

        // 3. 处理时间范围 (保持不变)
        if (startTime != null) {
            wrapper.ge(SysUser::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(SysUser::getCreateTime, endTime.with(LocalTime.MAX));
        }

        // 4. 👇 核心：处理多字段排序
        List<SortDTO> sorts = sysUserQuery.getSorts();

        // 情况A：如果前端传了排序字段，按前端要求排
        if (sorts != null && !sorts.isEmpty()) {
            for (SortDTO sort : sorts) {
                // 使用 MyBatis-Plus 的 apply 或者手动判断字段名映射
                // 这里推荐使用 switch 或者映射关系来处理驼峰转下划线，或者直接用数据库字段名
                // 为了安全，建议做白名单校验，防止 SQL 注入（虽然 MP 的 Lambda 一般不会，但字符串字段名要注意）

                // 前端传的是 "id" 或 "createTime"
                String field = sort.getField();
                boolean isAsc = "asc".equalsIgnoreCase(sort.getOrder());

                // 这里需要根据前端传的 prop 映射到实体字段
                if ("id".equals(field)) {
                    wrapper.orderBy(true, isAsc, SysUser::getId);
                } else if ("createTime".equals(field)) {
                    wrapper.orderBy(true, isAsc, SysUser::getCreateTime);
                }
                // 可以继续添加其他允许排序的字段...
            }
        } else {
            // 情况B：前端没传排序，使用后端默认排序（例如按创建时间倒序）
            wrapper.orderByDesc(SysUser::getCreateTime);
        }

        // 5. 分页查询
        Page<SysUser> p = sysUserMapper.selectPage(page, wrapper);

        // 6. 返回 DTO
        return PageDTO.of(p, SysUser.class);
    }

    @Override
    public List<SysUserExportExcelDTO> getExportUserList(SysUserQuery query) {
        // 1. 调用 Mapper 查询数据库实体
        List<SysUser> userList = this.selectSysUserList(query);

        // 2. 实体转 DTO（可以在这里处理一些复杂的转换逻辑）
        return userList.stream().map(user -> {
            SysUserExportExcelDTO dto = new SysUserExportExcelDTO();
            BeanUtils.copyProperties(user, dto); // 或使用 MapStruct 等工具
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 抽取公共的查询条件构建方法
     */
    private LambdaQueryWrapper<SysUser> buildQueryWrapper(SysUserQuery query) {

        Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "username", "email", "create_time", "is_enabled");

        return new LambdaQueryWrapper<SysUser>()
                // 1. 基础等值与模糊查询（使用带布尔条件的重载方法）
                .eq(query.getId() != null, SysUser::getId, query.getId())
                .like(StringUtils.isNotBlank(query.getUsername()), SysUser::getUsername, query.getUsername())
                .like(StringUtils.isNotBlank(query.getEmail()), SysUser::getEmail, query.getEmail())
                .eq(query.getIsEnabled() != null, SysUser::getIsEnabled, query.getIsEnabled())
                .eq(query.getDeleted() != null, SysUser::getDeleted, query.getDeleted())

                // 2. 时间范围查询（手动判空后使用 between）
                .between(query.getStartTime() != null && query.getEndTime() != null,
                        SysUser::getCreateTime, query.getStartTime(), query.getEndTime())

                // 3. 导出场景极致优化：只查需要的字段
                .select(SysUser::getId, SysUser::getUsername, SysUser::getEmail,
                        SysUser::getIsEnabled, SysUser::getCreateTime)

                // 4. 动态多字段排序处理
                .and(wrapper -> {
                    if (query.getSorts() != null && !query.getSorts().isEmpty()) {
                        for (SortDTO sort : query.getSorts()) {
                            // 校验字段名是否在白名单内，如果不在则跳过或抛出异常
                            if (!ALLOWED_SORT_FIELDS.contains(sort.getField())) {
                                continue;
                            }

                            boolean isAsc = "asc".equalsIgnoreCase(sort.getOrder());
                            wrapper.orderBy(true, isAsc, (SFunction<SysUser, Object>) v -> sort.getField());
                        }
                    } else {
                        // 默认按创建时间倒序
                        wrapper.orderByDesc(SysUser::getCreateTime);
                    }
                });
    }

    /**
     * 建议：如果你的数据量非常大（比如几十万条），
     * 强烈建议在 Mapper 里单独写一个 countExportUsers(query) 方法走数据库的 COUNT 语句，
     * 避免把全量数据拉到内存再算 size()，那样会抵消分页导出的防 OOM 优势。
     *
     * @param query
     * @return
     */
    @Override
    public long countExportUsers(SysUserQuery query) {
        LambdaQueryWrapper<SysUser> wrapper = buildQueryWrapper(query);
        return this.count(wrapper);
    }

    @Log(oper = "导出用户", module = "用户管理", bizType = BizType.EXPORT)
    @Override
    public List<SysUserExportExcelDTO> getExportUserListByPage(SysUserQuery query, int pageNum, int size) {
        // 1. 直接调用刚才封装的 buildQueryWrapper，复用所有的筛选、排序和 select 字段逻辑
        LambdaQueryWrapper<SysUser> wrapper = buildQueryWrapper(query);

        // 2. 使用 MyBatis-Plus 的物理分页（注意：需确保项目已配置 PaginationInnerInterceptor 分页插件）
        Page<SysUser> page = new Page<>(pageNum, size);
        IPage<SysUser> userPage = this.page(page, wrapper);

        // 3. 实体转 DTO
        return userPage.getRecords().stream().map(user -> {
            SysUserExportExcelDTO dto = new SysUserExportExcelDTO();
            BeanUtils.copyProperties(user, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Log(oper = "批量导入用户", module = "用户管理", bizType = BizType.IMPORT)
    @Override
    @Transactional(rollbackFor = Exception.class) // 加上事务注解，保证批量导入的原子性
    public void batchImportUsers(List<SysUserImportExcelDTO> excelList) {
        if (CollectionUtils.isEmpty(excelList)) {
            throw new BizException(ApiCode.IMPORT_FILE_BLANK);
        }

        // 1. 检查 Excel 内部是否有重复
        Set<String> usernameSet = new HashSet<>();
        Set<String> emailSet = new HashSet<>();

        for (int i = 0; i < excelList.size(); i++) {
            SysUserImportExcelDTO dto = excelList.get(i);
            // 检查内部重复
            if (!usernameSet.add(dto.getUsername())) {
                // 使用枚举 + 格式化字符串
                throw new BizException(
                        ApiCode.IMPORT_USERNAME_DUPLICATE,
                        String.format("第 %d 行用户名【%s】与前面行重复", i + 1, dto.getUsername()));
            }
            if (!emailSet.add(dto.getEmail())) {
                throw new BizException(
                        ApiCode.IMPORT_EMAIL_DUPLICATE,
                        String.format("第 %d 行邮箱【%s】与前面行重复", i + 1, dto.getEmail()));
            }
        }

        // 2. 检查数据库中是否已存在
        // 注意：这里直接复用上面收集的 usernameSet 和 emailSet
        List<String> existUsernames = sysUserMapper.selectList(
                new LambdaQueryWrapper<SysUser>().in(SysUser::getUsername, usernameSet)).stream()
                .map(SysUser::getUsername).collect(Collectors.toList());

        if (!existUsernames.isEmpty()) {
            throw new BizException(
                    ApiCode.IMPORT_USERNAME_EXISTS,
                    "已存在用户名：" + String.join(", ", existUsernames));
        }

        // 检查邮箱重复（同理）
        List<String> existEmails = sysUserMapper.selectList(
                new LambdaQueryWrapper<SysUser>().in(SysUser::getEmail, emailSet)).stream().map(SysUser::getEmail)
                .collect(Collectors.toList());

        if (!existEmails.isEmpty()) {
            throw new BizException(
                    ApiCode.IMPORT_EMAIL_EXISTS,
                    "已存在邮箱：" + String.join(", ", existEmails));
        }

        // 3. DTO 转实体，并设置默认值
        List<SysUser> userList = excelList.stream().map(dto -> {
            SysUser user = new SysUser();
            // 拷贝基础属性 (username, email, remark 等)
            BeanUtils.copyProperties(dto, user);
            user.setId(null);

            // 强制设置默认密码
            user.setPassword("123456");
            // 设置默认启用状态
            user.setIsEnabled(true);

            return user;
        }).collect(Collectors.toList());

        // 4. 批量插入数据库
        // 如果使用 MyBatis-Plus 的 IService，它自带分批逻辑，推荐
        // this.saveBatch(userList, 500); // 500 为分批插入的大小，防止 SQL 过长
        sysUserMapper.batchInsert(userList);
    }

    /**
     * 百万级-批量保存用户（被通用监听器按批次调用）
     * 动态批次大小：根据 JVM 可用内存动态调整 BATCH_COUNT（如 500~3000），避免单次事务过大导致数据库锁表或 OOM。
     * MySQL 批量写入开关：确保你的 JDBC 连接 URL 中带有 rewriteBatchedStatements=true，这能让 MyBatis
     * 的批量插入真正合并成一条 SQL 执行，性能提升数倍。
     * 多线程分 Sheet 导入：如果一个 Excel 有多个 Sheet，可以利用 CompletableFuture
     * 开启多线程并行读取和入库（注意线程池隔离）。
     * 这里的 @Transactional 保证了每 500 条数据的原子性：这500条要么全成功，要么全失败跳过。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveUsers(List<SysUser> userList) {
        if (CollectionUtils.isEmpty(userList))
            return;

        // 提取本批次的所有用户名和邮箱
        Set<String> batchUsernames = userList.stream().map(SysUser::getUsername).collect(Collectors.toSet());
        Set<String> batchEmails = userList.stream().map(SysUser::getEmail).filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 1. 检查数据库中是否已存在（仅针对本批次的数据进行查重，性能极高）
        List<String> existUsernames = sysUserMapper.selectList(
                new LambdaQueryWrapper<SysUser>().in(SysUser::getUsername, batchUsernames)).stream()
                .map(SysUser::getUsername).toList();

        List<String> existEmails = sysUserMapper.selectList(
                new LambdaQueryWrapper<SysUser>().in(SysUser::getEmail, batchEmails)).stream().map(SysUser::getEmail)
                .toList();

        // 2. 过滤掉重复的数据，只保留合法的
        List<SysUser> validUsers = userList.stream()
                .filter(user -> !existUsernames.contains(user.getUsername()))
                .filter(user -> user.getEmail() == null || !existEmails.contains(user.getEmail()))
                .collect(Collectors.toList());

        // 3. 批量插入合法的数据
        if (!validUsers.isEmpty()) {
            sysUserMapper.batchInsert(validUsers);
        }

        // 注意：这里没有抛出 BizException。在流式导入中，遇到重复数据通常是“跳过该行”，
        // 而不是让整个批次回滚。具体的行号报错在 Listener 或后续优化中补充。
    }

}
