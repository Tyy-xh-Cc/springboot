package com.zoujiangping.t3a.common.util;

import cn.hutool.core.collection.CollUtil;
import com.zoujiangping.t3a.common.base.TreeNode;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 树形结构工具类
 */
public class TreeUtil {

    /**
     * 构建多层级树形结构
     *
     * @param list          所有节点的列表（平铺数据）
     * @param rootParentId  根节点的父ID（通常是 0 或 null）
     * @param <T>           节点类型，必须实现 TreeNode 接口
     * @return 树形结构列表
     */
    public static <T extends TreeNode<T>> List<T> buildTree(List<T> list, Serializable rootParentId) {
        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
        }

        // 1. 将所有节点存入 Map，Key 为 ID，Value 为节点对象，用于 O(1) 查找父节点
        Map<Serializable, T> nodeMap = list.stream()
                .collect(Collectors.toMap(T::getId, Function.identity(), (key1, key2) -> key1));

        List<T> rootList = new ArrayList<>();

        // 2. 遍历所有节点，构建父子关系
        for (T node : list) {
            Serializable parentId = node.getParentId();

            // 判断是否为根节点
            if (parentId == null || Objects.equals(parentId, rootParentId)) {
                rootList.add(node);
            } else {
                // 不是根节点，尝试寻找父节点
                T parentNode = nodeMap.get(parentId);
                if (parentNode != null) {
                    // 如果父节点的 children 为空，初始化它
                    if (parentNode.getChildren() == null) {
                        parentNode.setChildren(new ArrayList<>());
                    }
                    // 将当前节点添加到父节点的 children 中
                    parentNode.getChildren().add(node);
                }
            }
        }

        return rootList;
    }
}
