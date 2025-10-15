package com.tylin.elastic.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.elastic.repository.ElasticsearchRepository;
import com.tylin.elastic.service.ElasticsearchService;
import org.springframework.stereotype.Repository;

/**
 * 用户仓库示例
 *
 * @author reagan
 */
@Repository
public class UserRepository extends ElasticsearchRepository<User> {
    public UserRepository(ElasticsearchService elasticsearchService, ObjectMapper objectMapper) {
        super(elasticsearchService, objectMapper, User.class);
    }
}
