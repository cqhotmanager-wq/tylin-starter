package com.chunyuw.lock;

import com.chunyuw.lock.config.LockProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LockBehaviorTest {
    @Test
    void lockPropertiesRejectInvalidAddress() {
        var properties = new LockProperties();
        properties.setAddress("http://localhost:6379");
        assertThrows(IllegalArgumentException.class, properties::validate);
        properties.setAddress("redis://localhost:6379");
        assertDoesNotThrow(properties::validate);
    }
}
