package com.hao.hao_blog_backend.config;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.teaopenapi.models.Config;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "sms.client")
@Data
public class SmsClientConfig {
    /**
     * 端点
     */
    private String endpoint;
    /**
     * keyID
     */
    private String accessKeyId;
    /**
     * keySecret
     */
    private String accessKeySecret;
    /**
     * 签名
     */
    private String signName;
    /**
     * 模板
     */
    private String templateCode;
    /**
     * 模板参数
     */
    private Map<String, String> templateParam;
    /**
     * 方案名称
     */
    private String schemeName;
    /**
     * 是否返回验证码
     */
    private Boolean returnVerifyCode;
    /**
     * 验证码长度
     */
    private Long codeLength;

    /**
     * 返回client
     * @return
     * @throws Exception
     */
    @Bean
    public  Client createClient() throws Exception {
        com.aliyun.teaopenapi.models.Config config = new Config()
                // 必填，System.getenv()表示从环境变量中获取AccessKey ID
                .setAccessKeyId(accessKeyId)
                // 必填，System.getenv()表示从环境变量中获取AccessKey Secret
                .setAccessKeySecret(accessKeySecret);
        // endpoint为对应产品的服务接入点
        config.endpoint = endpoint;
        return new Client(config);
    }
}
