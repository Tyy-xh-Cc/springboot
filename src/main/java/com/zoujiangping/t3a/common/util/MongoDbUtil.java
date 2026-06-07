package com.zoujiangping.t3a.common.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

/**
 * 企业级 MongoDB 通用工具类
 */
@Component
@RequiredArgsConstructor
public class MongoDbUtil {

    private final MongoTemplate mongoTemplate;

    // ================== 1. 基础新增操作 ==================
    /**
     * 保存或更新一条数据（根据ID判断，有则更新，无则新增）
     */
    public <T> T save(T entity) {
        return mongoTemplate.save(entity);
    }

    /**
     * 保存或更新到指定集合
     */
    public <T> T save(T entity, String collectionName) {
        return mongoTemplate.save(entity, collectionName);
    }

    /**
     * 强制插入一条数据（如果ID已存在会抛异常）
     */
    public <T> T insert(T entity) {
        return mongoTemplate.insert(entity);
    }

    /**
     * 高性能批量插入（使用 BulkOperations，比循环 insert 快几十倍）
     */
    public <T> List<T> insertBatch(List<T> entities, Class<T> clazz) {
        if (entities == null || entities.isEmpty()) return null;
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, clazz);
        bulkOps.insert(entities);
        bulkOps.execute();
        return entities;
    }

    // ================== 2. 基础查询操作 ==================
    /**
     * 根据主键ID查询单条数据
     */
    public <T> T findById(Object id, Class<T> clazz) {
        return mongoTemplate.findById(id, clazz);
    }

    /**
     * 根据主键ID查询单条数据（指定集合名）
     */
    public <T> T findById(Object id, Class<T> clazz, String collectionName) {
        return mongoTemplate.findById(id, clazz, collectionName);
    }

    /**
     * 查询集合中的所有数据（慎用，建议配合分页）
     */
    public <T> List<T> findAll(Class<T> clazz) {
        return mongoTemplate.findAll(clazz);
    }

    /**
     * 根据动态条件查询列表（Map条件）
     */
    public <T> List<T> findByMap(Map<String, Object> conditions, Class<T> clazz) {
        Query query = buildQuery(conditions);
        return mongoTemplate.find(query, clazz);
    }

    /**
     * 根据动态条件查询列表，并支持排序
     */
    public <T> List<T> findByMap(Map<String, Object> conditions, String sortField, boolean isAsc, Class<T> clazz) {
        Query query = buildQuery(conditions);
        if (sortField != null && !sortField.isEmpty()) {
            Sort sort = isAsc ? Sort.by(sortField).ascending() : Sort.by(sortField).descending();
            query.with(sort);
        }
        return mongoTemplate.find(query, clazz);
    }

    /**
     * 根据动态条件查询单条数据
     */
    public <T> T findOneByMap(Map<String, Object> conditions, Class<T> clazz) {
        Query query = buildQuery(conditions);
        return mongoTemplate.findOne(query, clazz);
    }

    // ================== 3. 分页查询操作 ==================
    /**
     * 分页查询（基于 Map 动态条件）
     * @param pageNum 页码（从1开始）
     * @param pageSize 每页条数
     */
    public <T> List<T> findByPage(Map<String, Object> conditions, int pageNum, int pageSize, Class<T> clazz) {
        Query query = buildQuery(conditions);
        query.skip((long) (pageNum - 1) * pageSize).limit(pageSize);
        return mongoTemplate.find(query, clazz);
    }

    /**
     * 分页查询并返回总记录数
     */
    public <T> long countByMap(Map<String, Object> conditions, Class<T> clazz) {
        Query query = buildQuery(conditions);
        return mongoTemplate.count(query, clazz);
    }

    // ================== 4. 更新操作 ==================
    /**
     * 局部更新第一条匹配的数据（$set）
     */
    public void updateFirst(Map<String, Object> conditions, Map<String, Object> updateFields, Class<?> clazz) {
        Query query = buildQuery(conditions);
        Update update = buildUpdate(updateFields);
        mongoTemplate.updateFirst(query, update, clazz);
    }

    /**
     * 局部更新所有匹配的数据（$set）
     */
    public void updateMulti(Map<String, Object> conditions, Map<String, Object> updateFields, Class<?> clazz) {
        Query query = buildQuery(conditions);
        Update update = buildUpdate(updateFields);
        mongoTemplate.updateMulti(query, update, clazz);
    }

    /**
     * 根据ID更新（Upsert：存在则更新，不存在则插入）
     */
    public <T> void upsertById(String id, Map<String, Object> updateFields, Class<T> clazz) {
        Query query = new Query(Criteria.where("_id").is(id));
        Update update = buildUpdate(updateFields);
        mongoTemplate.upsert(query, update, clazz);
    }

    // ================== 5. 删除操作 ==================
    /**
     * 根据ID删除数据
     */
    public void deleteById(Object id, Class<?> clazz) {
        Query query = new Query(Criteria.where("_id").is(id));
        mongoTemplate.remove(query, clazz);
    }

    /**
     * 根据条件删除第一条匹配的数据
     */
    public void deleteFirst(Map<String, Object> conditions, Class<?> clazz) {
        Query query = buildQuery(conditions);
        mongoTemplate.remove(query, clazz);
    }

    /**
     * 根据条件删除所有匹配的数据
     */
    public void deleteMulti(Map<String, Object> conditions, Class<?> clazz) {
        Query query = buildQuery(conditions);
        mongoTemplate.remove(query, clazz);
    }

    // ================== 6. 统计与高级聚合 ==================
    /**
     * 根据条件统计数据总量
     */
    public long count(Map<String, Object> conditions, Class<?> clazz) {
        Query query = buildQuery(conditions);
        return mongoTemplate.count(query, clazz);
    }

    /**
     * 执行自定义聚合查询（Aggregation）
     */
    public <T> AggregationResults<T> aggregate(Aggregation aggregation, String inputCollectionName, Class<T> outputClass) {
        return mongoTemplate.aggregate(aggregation, inputCollectionName, outputClass);
    }

    // ================== 内部私有辅助方法 ==================
    /**
     * 将 Map 转换为 Spring Data 的 Query 对象
     */
    private Query buildQuery(Map<String, Object> conditions) {
        Query query = new Query();
        if (conditions != null && !conditions.isEmpty()) {
            conditions.forEach((key, value) -> query.addCriteria(Criteria.where(key).is(value)));
        }
        return query;
    }

    /**
     * 将 Map 转换为 Spring Data 的 Update 对象
     */
    private Update buildUpdate(Map<String, Object> updateFields) {
        Update update = new Update();
        if (updateFields != null && !updateFields.isEmpty()) {
            updateFields.forEach(update::set);
        }
        return update;
    }
}

