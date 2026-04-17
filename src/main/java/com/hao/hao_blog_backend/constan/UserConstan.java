package com.hao.hao_blog_backend.constan;

public interface UserConstan {
    /**
     * 用户登录态
     */
    String USER_LOGIN_STATE = "user_login";
    /**
     * 默认角色
     */
    String DEFAULT_ROLE = "user";

    /**
     * vip劫色
     */
    String VIP_ROLE = "vip";

    /**
     * 管理员角色
     */
    String ADMIN_ROLE = "admin";

    /**
     * 手机号一分钟键值
     */
    String ONE_MINUTES = "sms:limit:1m:";
    /**
     * 一小时
     */
    String ONE_HOURS = "sms:limit:1h:";
    /**
     * 一天
     */
    String ONE_DAYS = "sms:limit:1d:";

    /**
     * 存储验证码前缀
     */
    String SMSPROFIX = "sms:code:";
}
