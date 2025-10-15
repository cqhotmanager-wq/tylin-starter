package com.tylin.elastic.example;

import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 用户服务示例
 *
 * @author reagan
 */
@Slf4j
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * 保存用户
     */
    public void saveUser(User user) {
        user.setCreateTime(new Date());
        boolean success = userRepository.save(user);
        if (success) {
            log.info("用户保存成功: {}", user.getName());
        } else {
            log.error("用户保存失败: {}", user.getName());
        }
    }

    /**
     * 根据 ID 查找用户
     */
    public User findUserById(String id) {
        return userRepository.findById(id);
    }

    /**
     * 根据姓名搜索用户
     */
    public List<User> findUsersByName(String name) {
        return userRepository.search(QueryBuilders.matchQuery("name", name));
    }

    /**
     * 根据年龄范围搜索用户
     */
    public List<User> findUsersByAgeRange(int minAge, int maxAge) {
        return userRepository.search(QueryBuilders.rangeQuery("age").gte(minAge).lte(maxAge));
    }

    /**
     * 删除用户
     */
    public boolean deleteUser(String id) {
        return userRepository.deleteById(id);
    }

    /**
     * 更新用户
     */
    public boolean updateUser(User user) {
        return userRepository.update(user);
    }
}
