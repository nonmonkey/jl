package com.example.app.l02di;

import org.springframework.stereotype.Service;

/** 第二个实现：同一个接口两个 Bean，注入时需要用 @Qualifier 指定名字 */
@Service("tencent")
public class TencentSmsService implements SmsService {

    public TencentSmsService() {
        System.out.println(">>> [TencentSmsService] 构造器执行");
    }

    @Override
    public String send(String phone) {
        return "【腾讯云】已向 " + phone + " 发送短信";
    }
}
