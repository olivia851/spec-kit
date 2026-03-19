package citic.famc.evaluation.exception;

import citic.famc.evaluation.common.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理所有Controller抛出的异常
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<Void> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("[业务异常] code={}, message={}, path={}", e.getCode(), e.getMessage(), request.getRequestURI());
        
        return ResponseResult.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理实体未找到异常
     */
    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseResult<Void> handleEntityNotFoundException(EntityNotFoundException e, HttpServletRequest request) {
        log.warn("[实体未找到] message={}, path={}", e.getMessage(), request.getRequestURI());
        
        return ResponseResult.error(404, e.getMessage());
    }

    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<Void> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        log.warn("[非法参数] message={}, path={}", e.getMessage(), request.getRequestURI());
        
        return ResponseResult.error(400, e.getMessage());
    }

    /**
     * 处理非法状态异常
     */
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<Void> handleIllegalStateException(IllegalStateException e, HttpServletRequest request) {
        log.warn("[非法状态] message={}, path={}", e.getMessage(), request.getRequestURI());
        
        return ResponseResult.error(400, e.getMessage());
    }

    /**
     * 处理参数验证异常（@Valid注解验证失败）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<Map<String, String>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException e, HttpServletRequest request) {
        log.warn("[参数验证失败] path={}", request.getRequestURI());
        
        Map<String, String> errors = e.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (oldValue, newValue) -> newValue
                ));
        
        return ResponseResult.error(400, "参数验证失败", errors);
    }

    /**
     * 处理绑定异常
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<Map<String, String>> handleBindException(BindException e, HttpServletRequest request) {
        log.warn("[参数绑定失败] path={}", request.getRequestURI());
        
        Map<String, String> errors = e.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (oldValue, newValue) -> newValue
                ));
        
        return ResponseResult.error(400, "参数绑定失败", errors);
    }

    /**
     * 处理HTTP消息不可读异常（JSON解析失败）
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<Void> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException e, HttpServletRequest request) {
        log.warn("[HTTP消息不可读] message={}, path={}", e.getMessage(), request.getRequestURI());
        
        return ResponseResult.error(400, "请求体格式错误，请检查JSON格式");
    }

    /**
     * 处理空指针异常
     */
    @ExceptionHandler(NullPointerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseResult<Void> handleNullPointerException(NullPointerException e, HttpServletRequest request) {
        log.error("[空指针异常] message={}, path={}, stack={}", e.getMessage(), request.getRequestURI(), e.getStackTrace());
        
        return ResponseResult.error(500, "系统内部错误：空指针异常");
    }

    /**
     * 处理所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseResult<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("[系统异常] message={}, path={}, stack={}", e.getMessage(), request.getRequestURI(), e);
        
        return ResponseResult.error(500, "系统内部错误：" + e.getMessage());
    }
}
