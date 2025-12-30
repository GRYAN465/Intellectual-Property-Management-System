package com.GJSMZ.patent.util;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

/**
 * 邮箱工具类（Spring Mail实现）
 * 支持发送HTML格式验证码邮件
 */
@Slf4j
@Component
public class EmailUtil {
    // 注入Spring Mail发送器（自动配置）
    @Autowired
    private JavaMailSender mailSender;

    // 发件人邮箱（从application.yml读取）
    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * 发送邮箱验证码
     * @param toEmail 接收验证码的邮箱地址
     * @param subject 邮件标题
     * @param content 邮件内容（支持HTML）
     * @return 发送是否成功
     */
    public boolean sendEmail(String toEmail, String subject, String content) {
        try {
            // 1. 创建MIME邮件对象（支持HTML、附件）
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            // 2. 设置邮件参数
            helper.setFrom(fromEmail); // 发件人（需与配置文件一致）
            helper.setTo(toEmail); // 收件人
            helper.setSubject(subject); // 邮件标题
            helper.setText(content, true); // 邮件内容（true表示支持HTML）

            // 3. 发送邮件
            mailSender.send(mimeMessage);
            log.info("邮箱验证码发送成功，收件人：{}", toEmail);
            return true;
        } catch (MessagingException e) {
            log.error("邮箱发送失败，收件人：{}，异常信息：{}", toEmail, e.getMessage(), e);
            return false;
        }
    }
}
