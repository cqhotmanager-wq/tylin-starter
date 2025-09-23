package com.tylin.data.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.tylin.common.util.SnowflakeIdUtils;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class BaseMetaObjectHandler implements MetaObjectHandler {

    @Autowired
    private SnowflakeIdUtils snowflakeIdUtils;

    @Override
    public void insertFill(MetaObject metaObject) {
        Object id = this.getFieldValByName("id", metaObject);
        if (id == null) {
            this.setFieldValByName("id", snowflakeIdUtils.nextId(), metaObject);
        }
        // 插入时填充
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        // 更新时填充
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}
