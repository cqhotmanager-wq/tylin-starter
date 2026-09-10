package com.chunyuw.data.testmapper;

import org.apache.ibatis.annotations.Param;

/**
 * 测试用户 Mapper。
 * <p>
 * 仅用于验证 starter 能扫描原生 MyBatis Mapper 接口并加载 XML 映射。
 *
 * @author reagan
 */
public interface TestUserMapper {

    /**
     * 根据用户 ID 查询用户名。
     *
     * @param id 用户 ID
     * @return 用户名
     */
    String selectNameById(@Param("id") Long id);
}
