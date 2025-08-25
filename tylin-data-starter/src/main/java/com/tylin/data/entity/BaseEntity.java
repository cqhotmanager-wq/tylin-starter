package com.tylin.data.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import javax.annotation.sql.DataSourceDefinition;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 实体类基类
 * 提供所有实体类的通用字段，包括创建时间、更新时间、创建者、更新者等审计字段
 * 实现Serializable接口，支持序列化
 * 使用@Data注解自动生成getter、setter、toString等方法
 * 
 * @author reagan
 */
@Data
public class BaseEntity implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 
     * 搜索值
     * 用于模糊搜索，不参与JSON序列化
     */
    @JsonIgnore
    private String searchValue;

    /** 
     * 创建者
     * 记录数据创建的用户标识
     */
    private String createBy;

    /** 
     * 创建时间
     * 记录数据创建的时间，格式为yyyy-MM-dd HH:mm:ss，时区为GMT+8
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 
     * 更新者
     * 记录数据最后更新的用户标识
     */
    private String updateBy;

    /** 
     * 更新时间
     * 记录数据最后更新的时间，格式为yyyy-MM-dd HH:mm:ss，时区为GMT+8
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 
     * 备注
     * 用于记录额外的说明信息
     */
    private String remark;

    /** 
     * 请求参数
     * 用于存储额外的请求参数，仅在非空时参与JSON序列化
     */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params;
}
