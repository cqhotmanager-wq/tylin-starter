package com.tylin.elastic.example;

import com.tylin.elastic.annotation.ElasticsearchDocument;
import com.tylin.elastic.annotation.ElasticsearchId;
import lombok.Data;

/**
 * 用户实体示例
 *
 * @author reagan
 */
@Data
@ElasticsearchDocument(
        indexName = "user",
        type = "_doc",
        createIndex = true,
        mapping = "{\"properties\":{\"name\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\"},\"email\":{\"type\":\"keyword\"},\"age\":{\"type\":\"integer\"},\"createTime\":{\"type\":\"date\"}}}"
)
public class User {
    @ElasticsearchId
    private String id;
    private String name;
    private String email;
    private Integer age;
    private java.util.Date createTime;
}
