package com.hao.hao_blog_backend.manager;

import cn.hutool.json.JSONUtil;
import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.teautil.models.RuntimeOptions;
import com.hao.hao_blog_backend.config.SmsClientConfig;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

@Component
public class SmsManager {

    @Resource
    private SmsClientConfig smsClientConfig;

    @Resource
    private Client client;

    /**
     * 传入手机号发送验证码
     * @param phone
     * @return
     * @throws Exception
     */
    public SendSmsVerifyCodeResponse sendPhoneSms(String phone) throws Exception {
       SendSmsVerifyCodeRequest request = new SendSmsVerifyCodeRequest();
       request.setPhoneNumber(phone);
       request.setSignName(smsClientConfig.getSignName());
       request.setTemplateCode(smsClientConfig.getTemplateCode());
       request.setTemplateParam(JSONUtil.toJsonStr(smsClientConfig.getTemplateParam()));
       request.setCodeLength(smsClientConfig.getCodeLength());
       request.setSchemeName(smsClientConfig.getSchemeName());
       request.setReturnVerifyCode(smsClientConfig.getReturnVerifyCode());
       RuntimeOptions runtimeOptions = new RuntimeOptions();
       return client.sendSmsVerifyCodeWithOptions(request,runtimeOptions);
    }
}
