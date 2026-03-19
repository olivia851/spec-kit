package citic.famc.evaluation.exception;

import lombok.Getter;

/**
 * 错误码枚举
 * 统一定义业务错误码
 */
@Getter
public enum ErrorCode {
    // 成功
    SUCCESS(200, "操作成功"),

    // 客户端错误
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "无权限操作"),
    NOT_FOUND(404, "资源未找到"),

    // 认证错误
    AUTH_ERROR(1000, "认证失败"),
    TOKEN_EXPIRED(1001, "Token已过期"),
    TOKEN_INVALID(1002, "Token无效"),
    ACCOUNT_LOCKED(1003, "账户已被锁定"),
    ACCOUNT_DISABLED(1004, "账户已禁用"),
    CREDENTIALS_EXPIRED(1005, "凭证已过期"),

    // 业务错误
    DUPLICATE_CODE(1101, "编码已存在"),
    DUPLICATE_USERNAME(1102, "用户名已存在"),
    DUPLICATE_EMAIL(1103, "邮箱已存在"),
    INVALID_WEIGHT(1110, "权重必须在0-1之间"),
    WEIGHT_SUM_ERROR(1111, "权重总和必须为1"),
    INVALID_PERIOD(1112, "周期格式错误，应为YYYY-MM"),
    DATA_NOT_FOUND(1113, "数据不存在"),
    CALCULATION_ERROR(1114, "计算失败"),
    DATA_EXISTS(1115, "数据已存在"),
    IMPORT_PARTIAL_FAILURE(1116, "导入完成，部分数据失败"),
    FILE_READ_ERROR(1117, "文件读取失败"),
    RESOURCE_NOT_FOUND(1118, "资源不存在"),
    PARAM_ERROR(1119, "参数错误"),

    // 系统错误
    INTERNAL_ERROR(500, "系统内部错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),
    DATABASE_ERROR(510, "数据库操作失败"),
    CACHE_ERROR(511, "缓存操作失败");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
