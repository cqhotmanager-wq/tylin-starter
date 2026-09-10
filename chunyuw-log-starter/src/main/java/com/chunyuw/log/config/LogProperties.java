package com.chunyuw.log.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 日志 Starter 配置。
 */
@ConfigurationProperties("app.logging")
public class LogProperties {
    private boolean enabled = true;
    private String directory = "logs";
    private String traceHeader = "X-Trace-Id";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getDirectory() {
        return directory;
    }

    public void setDirectory(String directory) {
        this.directory = directory;
    }

    public String getTraceHeader() {
        return traceHeader;
    }

    public void setTraceHeader(String traceHeader) {
        this.traceHeader = traceHeader;
    }

    public void validate() {
        if (directory == null || directory.isBlank())
            throw new IllegalArgumentException("app.logging.directory 不能为空");
        if (traceHeader == null || traceHeader.isBlank())
            throw new IllegalArgumentException("app.logging.trace-header 不能为空");
    }
}
