package com.chunyuw.log.service;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.config.Configurator;

/**
 * 提供运行期日志级别读取和调整能力。
 */
public class LoggingLevelService {
    public String getLevel(String loggerName) {
        if (loggerName == null || loggerName.isBlank()) throw new IllegalArgumentException("logger名称不能为空");
        var logger = org.apache.logging.log4j.LogManager.getLogger(loggerName);
        return logger.getLevel().name();
    }

    public void setLevel(String loggerName, String level) {
        if (loggerName == null || loggerName.isBlank() || level == null) {
            throw new IllegalArgumentException("logger名称和日志级别不能为空");
        }
        try {
            Configurator.setLevel(loggerName, Level.valueOf(level.toUpperCase()));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("日志级别非法: " + level, ex);
        }
    }
}
