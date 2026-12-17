package com.example.app.l02di;

import org.springframework.stereotype.Service;

/**
 * 【第 2 课】@Service：把这个类交给 Spring 管理（注册成一个 Bean）
 * Spring 启动时扫描到注解 → 反射 new 好放进"容器"（一个大 Map）
 * 谁需要，谁就声明注入，不用自己 new
 */
@Service
public class AliyunSmsService implements SmsService {

    public AliyunSmsService() {
        System.out.println(">>> [AliyunSmsService] 构造器执行（它比 DIController 先创建，因为 DIController 依赖它）");
    }

    @Override
    public String send(String phone) {
        return "【阿里云】已向 " + phone + " 发送短信";
    }
}
