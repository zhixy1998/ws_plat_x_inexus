package com.persee.workstation.common.exception;

import com.persee.workstation.common.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j; // 引入日志
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.stream.Collectors;

@Slf4j // 加上日志注解，便于排查未知异常
@ControllerAdvice
public class GlobalExceptionHandler {

    // 1. 处理业务异常
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<String>> handleBusinessException(BusinessException ex, HttpServletRequest request) {
        String errorCode = ex.getErrorCode();
        Object[] args = ex.getArgs();

        Result<String> result = (errorCode != null && !errorCode.isEmpty())
                ? Result.failCode(errorCode, args)
                : Result.fail(ex.getErrorMessage());

        return buildResponse(result, request);
    }

    // 2. 处理 @RequestBody 配合 @Valid 触发的 JSON 校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<String>> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return buildResponse(Result.fail(errorMessage), request);
    }

    // 3. 处理表单参数绑定异常（补充！处理 ?page=xxx 这种 GET 传参）
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<String>> handleBindException(BindException ex, HttpServletRequest request) {
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return buildResponse(Result.fail(errorMessage), request);
    }

    // 4. 处理单个参数校验异常（补充！处理 @NotBlank String name 这种直接加在方法参数上的）
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<String>> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        String errorMessage = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        return buildResponse(Result.fail(errorMessage), request);
    }

    // 5. 处理通用异常
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<String>> handleGeneralException(Exception ex, HttpServletRequest request) {
        // 重点：未知异常必须打印日志，否则线上排查困难
        log.error("系统发生未知异常: ", ex);

        // 返回给前端友好提示，不暴露堆栈细节
        return buildResponse(Result.fail("系统繁忙，请稍后再试"), request);
    }

    // ================= 抽取公共构建方法 =================

    /**
     * 统一构建 ResponseEntity，区分是否是 SSE 请求
     */
    private ResponseEntity<Result<String>> buildResponse(Result<String> result, HttpServletRequest request) {
        if (isSseRequest(request)) {
            // SSE 请求通常需要立即返回文本或 JSON，不适用标准的流式输出
            return ResponseEntity.status(HttpStatus.OK)
                    .contentType(MediaType.APPLICATION_JSON) // 修正：对象建议用 JSON 格式返回
                    .body(result);
        }
        // 常规请求，一律返回 200 HTTP 状态码，具体错误看 Result 里的 code
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    private boolean isSseRequest(HttpServletRequest request) {
        String acceptHeader = request.getHeader("Accept");
        return acceptHeader != null && acceptHeader.contains("text/event-stream");
    }
}