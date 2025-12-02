package com.tylin.data.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mybatisflex.annotation.Column;

import java.time.LocalDateTime;

public class BaseCreateAtEntity extends BaseEntity {

    @Column(value = "created_at", onInsertValue = "now()")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;
}
