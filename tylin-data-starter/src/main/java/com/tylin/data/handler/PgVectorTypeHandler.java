package com.tylin.data.handler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.postgresql.util.PGobject;
import org.springframework.stereotype.Component;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * PostgreSQL 向量类型处理器 (基于 float 数组)
 * 用于处理 pgvector 扩展的 vector 数据类型
 */
@Component
public class PgVectorTypeHandler extends BaseTypeHandler<float[]> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, float[] parameter, JdbcType jdbcType) throws SQLException {
        PGobject pgObject = new PGobject();
        pgObject.setType("vector");
        // 将 float 数组转换为 PostgreSQL vector 格式的字符串
        pgObject.setValue(arrayToVectorString(parameter));
        ps.setObject(i, pgObject);
    }

    @Override
    public float[] getNullableResult(ResultSet rs, String columnName) throws SQLException {
        Object obj = rs.getObject(columnName);
        return parseVector(obj);
    }

    @Override
    public float[] getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        Object obj = rs.getObject(columnIndex);
        return parseVector(obj);
    }

    @Override
    public float[] getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        Object obj = cs.getObject(columnIndex);
        return parseVector(obj);
    }

    /**
     * 将 float 数组转换为 PostgreSQL vector 字符串格式
     */
    private String arrayToVectorString(float[] vector) {
        if (vector == null || vector.length == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < vector.length; i++) {
            sb.append(vector[i]);
            if (i < vector.length - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * 解析 PostgreSQL vector 对象为 float 数组
     */
    private float[] parseVector(Object obj) throws SQLException {
        if (obj == null) {
            return null;
        }
        
        if (obj instanceof PGobject) {
            PGobject pgObject = (PGobject) obj;
            String value = pgObject.getValue();
            return parseVectorString(value);
        } else if (obj instanceof String) {
            return parseVectorString((String) obj);
        }
        
        throw new SQLException("Unexpected vector type: " + obj.getClass().getName());
    }

    /**
     * 解析 vector 字符串为 float 数组
     */
    private float[] parseVectorString(String vectorString) {
        if (vectorString == null || vectorString.isEmpty() || "[]".equals(vectorString)) {
            return new float[0];
        }
        
        // 移除中括号和空格
        String trimmed = vectorString.trim();
        if (trimmed.startsWith("[")) {
            trimmed = trimmed.substring(1);
        }
        if (trimmed.endsWith("]")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        
        if (trimmed.isEmpty()) {
            return new float[0];
        }
        
        String[] parts = trimmed.split(",");
        float[] vector = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            vector[i] = Float.parseFloat(parts[i].trim());
        }
        return vector;
    }
}