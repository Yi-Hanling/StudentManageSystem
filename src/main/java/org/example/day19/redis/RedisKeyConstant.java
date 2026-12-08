package org.example.day19.redis;

public class RedisKeyConstant {
    // 学生模块 - 缓存前缀（cacheName，给@Cacheable使用，不带%s）
    public static final String STUDENT_INFO = "student:info";    // 学生详情
    public static final String STUDENT_LIST = "student:list";    // 学生分页列表
    public static final String STUDENT_STAT = "student:stat";    // 学生统计信息（把count改成stat更简洁）

    // 过期时间 单位：秒
    public static final long STUDENT_INFO_TTL = 30 * 60;  // 详情30分钟
    public static final long STUDENT_NULL_TTL = 60;       // 空缓存 1分钟（防穿透）
    public static final long STUDENT_LIST_TTL = 5 * 60;   // 列表5分钟
    public static final long STUDENT_STAT_TTL = 10 * 60;  // 统计10分钟
}
