package com.persee.workstation.common.result;

import lombok.Data;
import java.util.Arrays;

/**
 * 全局统一返回结果类
 */
@Data
public class Result<T> {

    // 返回码
    private Integer code;

    // 返回消息（前端直接展示的文本）
    private String message;

    // 消息码（来自 YAML 配置，例如 '00104004'，由拦截器负责翻译）
    private String messageCode;

    // 占位符参数（用于 MessageFormat 格式化，例如 {0}, {1}）
    private Object[] obj;

    // 返回数据
    private T data;

    public Result() {}

    // ================= 私有构建方法（统一出口） =================

    private static <T> Result<T> build(T data, Integer code, String message, String messageCode, Object... obj) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setMessageCode(messageCode);
        if (obj != null && obj.length > 0) {
            result.setObj(obj);
        }
        if (data != null) {
            result.setData(data);
        }
        return result;
    }

    // 处理普通文本消息
    private static <T> Result<T> buildText(T data, Integer code, String message) {
        return build(data, code, message, null);
    }

    // 处理消息码（自动将 messageCode 暂存到 message 中，等待拦截器翻译）
    private static <T> Result<T> buildCode(T data, Integer code, String messageCode, Object... obj) {
        return build(data, code, messageCode, messageCode, obj);
    }

    // ================= 成功类方法 (SUCCESS) =================

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> ok(T data) {
        return buildText(data, ResultCodeEnum.SUCCESS.getCode(), ResultCodeEnum.SUCCESS.getMessage());
    }

    // 传入自定义文本
    public static <T> Result<T> okMsg(String message) {
        return buildText(null, ResultCodeEnum.SUCCESS.getCode(), message);
    }

    // 传入消息码和参数（显式声明，避免与 ok(T) 冲突）
    public static <T> Result<T> okCode(String messageCode, Object... obj) {
        return buildCode(null, ResultCodeEnum.SUCCESS.getCode(), messageCode, obj);
    }

    // 传入数据 + 消息码和参数
    public static <T> Result<T> okCode(T data, String messageCode, Object... obj) {
        return buildCode(data, ResultCodeEnum.SUCCESS.getCode(), messageCode, obj);
    }

    // ================= 警告类方法 (WARN) =================

    public static <T> Result<T> warn() {
        return warn(null);
    }

    public static <T> Result<T> warn(T data) {
        return buildText(data, ResultCodeEnum.WARN.getCode(), ResultCodeEnum.WARN.getMessage());
    }

    public static <T> Result<T> warnMsg(String message) {
        return buildText(null, ResultCodeEnum.WARN.getCode(), message);
    }

    public static <T> Result<T> warnCode(String messageCode, Object... obj) {
        return buildCode(null, ResultCodeEnum.WARN.getCode(), messageCode, obj);
    }

    // ================= 失败类方法 (FAIL) =================

    public static <T> Result<T> fail() {
        return fail(null);
    }

    public static <T> Result<T> fail(T data) {
        return buildText(data, ResultCodeEnum.FAIL.getCode(), ResultCodeEnum.FAIL.getMessage());
    }

    public static <T> Result<T> failMsg(String message) {
        return buildText(null, ResultCodeEnum.FAIL.getCode(), message);
    }

    public static <T> Result<T> failCode(String messageCode, Object... obj) {
        return buildCode(null, ResultCodeEnum.FAIL.getCode(), messageCode, obj);
    }

    // 自定义状态码和文本（极少使用，但保留扩展性）
    public static <T> Result<T> failMsg(Integer code, String message) {
        return buildText(null, code, message);
    }

    // ================= 参数校验失败类方法 (ARGUMENT_VALID_ERROR) =================

    public static <T> Result<T> checkFail() {
        return checkFail(null);
    }

    public static <T> Result<T> checkFail(T data) {
        return buildText(data, ResultCodeEnum.ARGUMENT_VALID_ERROR.getCode(), ResultCodeEnum.ARGUMENT_VALID_ERROR.getMessage());
    }

    public static <T> Result<T> checkFailMsg(String message) {
        return buildText(null, ResultCodeEnum.ARGUMENT_VALID_ERROR.getCode(), message);
    }

    public static <T> Result<T> checkFailCode(String messageCode, Object... obj) {
        return buildCode(null, ResultCodeEnum.ARGUMENT_VALID_ERROR.getCode(), messageCode, obj);
    }

    // ================= 实例链式调用方法 =================

    public Result<T> message(String msg) {
        this.setMessage(msg);
        return this;
    }

    public Result<T> code(Integer code) {
        this.setCode(code);
        return this;
    }

    public Result<T> messageCode(String messageCode) {
        this.setMessageCode(messageCode);
        this.setMessage(messageCode); // 暂存，等待拦截器处理
        return this;
    }

    public Result<T> obj(Object... obj) {
        this.setObj(obj);
        return this;
    }
}
