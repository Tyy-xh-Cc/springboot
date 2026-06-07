package com.zoujiangping.t3a.common.base;

import java.io.Serializable;
import java.util.List;

/**
 * 树节点通用接口
 * @param <T> 具体的节点类型（例如 MenuTreeVO）
 */
public interface TreeNode<T extends TreeNode<T>> extends Serializable {

    /**
     * 获取节点ID
     */
    Long getId();

    /**
     * 获取父节点ID
     */
    Long getParentId();

    /**
     * 设置子节点列表
     */
    void setChildren(List<T> children);

    /**
     * 获取子节点列表
     */
    List<T> getChildren();
}
