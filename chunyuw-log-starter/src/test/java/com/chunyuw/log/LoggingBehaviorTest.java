package com.chunyuw.log;

import com.chunyuw.log.config.LogProperties;
import com.chunyuw.log.service.LoggingLevelService;
import com.chunyuw.log.web.TraceIdFilter;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoggingBehaviorTest {
    @Test
    void runtimeLevelCanBeChangedAndRead() {
        var service = new LoggingLevelService();
        service.setLevel("com.chunyuw.test", "DEBUG");
        assertEquals("DEBUG", service.getLevel("com.chunyuw.test"));
        assertThrows(IllegalArgumentException.class, () -> service.setLevel("com.chunyuw.test", "INVALID"));
    }

    @Test
    void traceFilterCleansMdcAfterRequest() throws Exception {
        var properties = new LogProperties();
        var filter = new TraceIdFilter(properties);
        var request = mock(jakarta.servlet.http.HttpServletRequest.class);
        var response = mock(jakarta.servlet.http.HttpServletResponse.class);
        FilterChain chain = (req, res) -> assertEquals("trace-1", MDC.get("traceId"));
        when(request.getHeader("X-Trace-Id")).thenReturn("trace-1");
        filter.doFilter(request, response, chain);
        assertNull(MDC.get("traceId"));
        verify(response).setHeader("X-Trace-Id", "trace-1");
    }

    @Test
    void invalidLogPropertiesAreRejected() {
        var properties = new LogProperties();
        properties.setDirectory(" ");
        assertThrows(IllegalArgumentException.class, properties::validate);
    }
}
