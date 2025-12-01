package com.tylin.data.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 树形结构实体基类
 * <p>
 * 提供树形结构所需的通用字段，包括父级ID、祖级列表、显示顺序等
 * 继承自 BaseEntity，包含基础的审计字段和逻辑删除功能
 * 
 * @author reagan
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TreeEntity extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 父菜单名称 */
    private String parentName;

    /** 父菜单ID */
    private Long parentId;

    /** 显示顺序 */
    private Integer orderNum;

    /** 祖级列表 */
    private String ancestors;

}