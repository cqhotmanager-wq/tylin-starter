package com.tylin.data.sharding.annotation;

import java.lang.annotation.*;

/**
 * 分表拦截注解
 * 用于标记 Mapper 接口或方法需要进行分表拦截处理
 * 
 * <p>使用场景：
 * <ul>
 *   <li>只有加了此注解的 Mapper 接口才会进行分表拦截</li>
 *   <li>只有加了此注解的 Mapper 方法才会进行分表拦截</li>
 * </ul>
 * 
 * <p>示例：
 * <pre>
 * // 标记整个 Mapper 接口需要分表拦截
 * {@code @Sharding}
 * public interface UserMapper extends BaseMapper&lt;User&gt; {
 * }
 * 
 * // 标记特定方法需要分表拦截
 * public interface OrderMapper extends BaseMapper&lt;Order&gt; {
 *     {@code @Sharding}
 *     Order selectById(Long id);
 *     
 *     // 其他方法不会进行分表拦截
 *     List&lt;Order&gt; findAll();
 * }
 * </pre>
 *
 * @author tylin
 * @since 1.0.0
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Sharding {
}
