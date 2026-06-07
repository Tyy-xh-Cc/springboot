package com.zoujiangping.t3a;

import com.zoujiangping.t3a.common.util.EmailSenderUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;

@SpringBootTest
public class EmailTest {
    @Autowired
    private EmailSenderUtil email;

      @Test
     void testEmail() throws Exception {
        String[] to = {"200580231@qq.com"};
        String[] cc = {"200580231@qq.com"};
        String[] bcc = {"200580231@qq.com"};
        boolean isSuccess = email.sendSimpleEmail(to, cc,bcc,"期末复习 & 实训项目 🐯 ！！！", "你准备好了吗？");
          System.out.println("发送结果1：" + isSuccess);

        // html 字符串
        String html = "<!DOCTYPE html>" +
                "<html lang=\"zh-CN\">" +
                "<header></header>" +
                "<body>" +
                "<div><a href=\"https://www.baidu.com\">  html 邮箱测试 百度  </a></div>" +
                "</body>" +
                "</html>";

        isSuccess = email.sendHtmlMail(to, cc,bcc,"期末复习 & 实训项目🐯！",html);
          System.out.println("发送结果2：" + isSuccess);

        // 模板参数
        Map<String, Object> map = new HashMap<>();
        map.put("username", "期末复习 & 实训项目 测试用java thymeleaf 模板发送邮件 ");

        isSuccess = email.sendTemplateMail(to ,cc,bcc, "测试小猪头", "emails/templateEmail", map);

        System.out.println("发送结果3：" + isSuccess);
    }
}
