package com.chunyuw.common;

import com.chunyuw.common.exception.ServiceException;
import com.chunyuw.common.response.ApiResponse;
import com.chunyuw.common.response.Result;
import com.chunyuw.common.util.Assert;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import static org.junit.jupiter.api.Assertions.*;

class ResultAndAssertTest {
    @Test
    void resultContainsStableSuccessContract() {
        Result<String> result = Result.success("ok");
        assertTrue(result.success());
        assertEquals("ok", result.data());
    }

    @Test
    void assertRejectsBlankValuesWithBusinessException() {
        assertThrows(ServiceException.class, () -> Assert.notBlank(" ", "参数不能为空"));
    }

    @Test
    void apiResponseCarriesTraceIdFromMdc() {
        MDC.put("traceId", "trace-001");
        try {
            ApiResponse<String> response = ApiResponse.success("ok");
            assertEquals("trace-001", response.traceId());
            assertEquals("trace-001", response.getTraceId());
        } finally {
            MDC.remove("traceId");
        }
    }
}
