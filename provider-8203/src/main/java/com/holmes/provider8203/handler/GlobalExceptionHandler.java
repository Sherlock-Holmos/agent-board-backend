package com.holmes.provider8203.handler;

import com.holmes.provider8203.dto.response.ApiResponse;
import com.holmes.provider8203.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Map<String, Long> exceptionRateLimit = new ConcurrentHashMap<>();
    private static final long RATE_LIMIT_WINDOW_MS = 60000; // 1分钟窗口

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusinessException(
            BusinessException e, HttpServletRequest request) {

        String traceId = generateTraceId();
        String requestInfo = getRequestInfo(request);

        log.warn("业务异常 [TraceId: {}] - {}: {} | {}",
                traceId, e.getErrorCode(), e.getMessage(), requestInfo);

        ApiResponse<Object> response = ApiResponse.error(
                e.getHttpStatus(),
                e.getMessage(),
                e.getErrorCode()
        );
        enhanceResponse(response, traceId, request);

        return ResponseEntity.status(e.getHttpStatus()).body(response);
    }

    /**
     * 处理参数校验异常 - 增强错误信息结构
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(
            MethodArgumentNotValidException e, HttpServletRequest request) {

        Map<String, Object> errorDetails = new HashMap<>();
        e.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            String rejectedValue = ((FieldError) error).getRejectedValue() != null ?
                    ((FieldError) error).getRejectedValue().toString() : "null";

            errorDetails.put(fieldName, Map.of(
                    "message", errorMessage,
                    "rejectedValue", rejectedValue,
                    "field", fieldName
            ));
        });

        String traceId = generateTraceId();
        log.warn("参数校验失败 [TraceId: {}] - 路径: {} | 错误详情: {}",
                traceId, request.getRequestURI(), errorDetails);

        ApiResponse<Object> response = ApiResponse.error(
                HttpStatus.BAD_REQUEST.value(),
                "请求参数校验失败",
                "VALIDATION_ERROR"
        );
        enhanceResponse(response, traceId, request);
        response.setDebugInfo(Map.of("fieldErrors", errorDetails));

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * 处理缺少请求头异常（您之前遇到的Authorization问题）
     */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiResponse<Object>> handleMissingRequestHeaderException(
            MissingRequestHeaderException e, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("请求头缺失 [TraceId: {}] - 头名称: {} | 路径: {}",
                traceId, e.getHeaderName(), request.getRequestURI());

        ApiResponse<Object> response = ApiResponse.error(
                HttpStatus.BAD_REQUEST.value(),
                String.format("缺少必要的请求头: %s", e.getHeaderName()),
                "MISSING_HEADER"
        );
        enhanceResponse(response, traceId, request);
        response.setDebugInfo(Map.of("requiredHeader", e.getHeaderName()));

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * 处理参数类型不匹配异常
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleTypeMismatchException(
            MethodArgumentTypeMismatchException e, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.warn("参数类型不匹配 [TraceId: {}] - 参数: {} | 期望类型: {} | 实际值: {}",
                traceId, e.getName(), e.getRequiredType(), e.getValue());

        ApiResponse<Object> response = ApiResponse.error(
                HttpStatus.BAD_REQUEST.value(),
                String.format("参数'%s'类型不匹配", e.getName()),
                "TYPE_MISMATCH"
        );
        enhanceResponse(response, traceId, request);
        response.setDebugInfo(Map.of(
                "parameter", e.getName(),
                "expectedType", e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "unknown",
                "actualValue", e.getValue() != null ? e.getValue().toString() : "null"
        ));

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * 处理数据库访问异常
     */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataAccessException(
            DataAccessException e, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.error("数据库访问异常 [TraceId: {}] - 路径: {} | 异常类型: {}",
                traceId, request.getRequestURI(), e.getClass().getSimpleName(), e);

        ApiResponse<Object> response = ApiResponse.error(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                isProduction() ? "数据库服务暂时不可用" : e.getMessage(),
                "DATABASE_ERROR"
        );
        enhanceResponse(response, traceId, request);

        if (!isProduction()) {
            response.setDebugInfo(Map.of(
                    "exception", e.getClass().getName(),
                    "message", e.getMessage()
            ));
        }

        return ResponseEntity.internalServerError().body(response);
    }

    /**
     * 处理404异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFoundException(
            NoHandlerFoundException e, HttpServletRequest request) {

        String traceId = generateTraceId();
        log.info("接口不存在 [TraceId: {}] - 方法: {} | 路径: {}",
                traceId, e.getHttpMethod(), e.getRequestURL());

        ApiResponse<Object> response = ApiResponse.error(
                HttpStatus.NOT_FOUND.value(),
                String.format("接口 %s %s 不存在", e.getHttpMethod(), e.getRequestURL()),
                "ENDPOINT_NOT_FOUND"
        );
        enhanceResponse(response, traceId, request);

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * 处理其他所有异常 - 添加频率限制防止日志风暴
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGlobalException(
            Exception e, HttpServletRequest request) {

        String traceId = generateTraceId();
        String exceptionKey = e.getClass().getSimpleName();

        // 频率限制：同一异常1分钟内只记录一次完整堆栈
        if (shouldLogStackTrace(exceptionKey)) {
            log.error("系统异常 [TraceId: {}] - 类型: {} | 路径: {}",
                    traceId, exceptionKey, request.getRequestURI(), e);
        } else {
            log.warn("系统异常 [TraceId: {}] - 类型: {} | 消息: {} | 路径: {}",
                    traceId, exceptionKey, e.getMessage(), request.getRequestURI());
        }

        ApiResponse<Object> response = ApiResponse.error(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                isProduction() ? "服务器内部错误" : e.getMessage(),
                "INTERNAL_SERVER_ERROR"
        );
        enhanceResponse(response, traceId, request);

        if (!isProduction()) {
            response.setDebugInfo(Map.of(
                    "exception", e.getClass().getName(),
                    "message", e.getMessage()
            ));
        }

        return ResponseEntity.internalServerError().body(response);
    }

    /**
     * ========== 工具方法 ==========
     */

    private String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    private String getRequestInfo(HttpServletRequest request) {
        return String.format("方法: %s, 路径: %s, 参数: %s",
                request.getMethod(),
                request.getRequestURI(),
                request.getQueryString() != null ? request.getQueryString() : "无");
    }

    private void enhanceResponse(ApiResponse<Object> response, String traceId, HttpServletRequest request) {
        response.setTraceId(traceId);
        response.setPath(request.getRequestURI());
        response.setTimestamp(java.time.LocalDateTime.now());
    }

    private boolean isProduction() {
        return "prod".equals(System.getenv("SPRING_PROFILES_ACTIVE"));
    }

    private boolean shouldLogStackTrace(String exceptionKey) {
        long currentTime = System.currentTimeMillis();
        Long lastLogTime = exceptionRateLimit.get(exceptionKey);

        if (lastLogTime == null || currentTime - lastLogTime > RATE_LIMIT_WINDOW_MS) {
            exceptionRateLimit.put(exceptionKey, currentTime);
            return true;
        }
        return false;
    }
}