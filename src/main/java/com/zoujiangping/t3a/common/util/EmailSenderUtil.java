package com.zoujiangping.t3a.common.util;

import jakarta.activation.FileDataSource;
import jakarta.annotation.PostConstruct;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeUtility;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 邮件发送工具类（支持 static 调用）
 *
 * @author 8023
 */
@Component
@RequiredArgsConstructor
public class EmailSenderUtil {

    /** 必须为 final，否则 Spring 不会注入 */
    private final JavaMailSenderImpl javaMailSenderImpl;
    private final TemplateEngine templateEngine;

    /** 静态持有 */
    private static EmailSenderUtil emailSenderUtil;

    /** 初始化标志 */
    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);

    @PostConstruct
    public void init() {
        emailSenderUtil = this;
        INITIALIZED.set(true);
    }

    /** 确保已初始化 */
    private static void ensureInitialized() {
        if (!INITIALIZED.get()) {
            throw new IllegalStateException(
                    "EmailSenderUtil 尚未初始化，请确保 Spring 容器已启动"
            );
        }
    }

    /** 基础 MimeMessage 构造器 */
    private MimeMessageHelper getMimeMessage(
            MimeMessage mimeMessage,
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String content,
            boolean isHtml) throws MessagingException {

        MimeMessageHelper messageHelper =
                new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());

        messageHelper.setFrom(
                Objects.requireNonNull(emailSenderUtil.javaMailSenderImpl.getUsername()));
        messageHelper.setTo(to);
        messageHelper.setCc(cc);
        messageHelper.setBcc(bcc);
        messageHelper.setSubject(subject);
        messageHelper.setText(content, isHtml);

        return messageHelper;
    }

    /** 渲染 Thymeleaf 模板 */
    private String getTemplateContent(String template, Map<String, Object> map, Context context) {
        context.setVariables(map);
        return emailSenderUtil.templateEngine.process(template, context);
    }

    /** 添加附件 */
    private MimeMessage getAttachment(
            MimeMessage mimeMessage,
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String content,
            boolean isHtml,
            List<Map<String, String>> list) throws MessagingException, UnsupportedEncodingException {

        MimeMessageHelper messageHelper =
                getMimeMessage(mimeMessage, to, cc, bcc, subject, content, isHtml);

        for (Map<String, String> map : list) {
            String filePath = map.get("filepath");
            String fileName = map.get("fileName");

            File file = new File(filePath);
            FileDataSource dataSource = new FileDataSource(file);

            if (!StringUtils.hasText(fileName)) {
                fileName = dataSource.getName();
            }

            messageHelper.addAttachment(
                    MimeUtility.encodeWord(fileName, StandardCharsets.UTF_8.name(), "Q"),
                    dataSource
            );
        }
        return mimeMessage;
    }

    /** 静态方法入口 */
    public static boolean sendSimpleEmail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String content) throws Exception {

        ensureInitialized();
        return emailSenderUtil.doSendSimpleEmail(to, cc, bcc, subject, content);
    }

    /** 实例方法 */
    private boolean doSendSimpleEmail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String content) throws Exception {

        subject = MimeUtility.encodeWord(subject, StandardCharsets.UTF_8.name(), "Q");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(
                Objects.requireNonNull(javaMailSenderImpl.getUsername()));
        message.setTo(to);
        message.setCc(cc);
        message.setBcc(bcc);
        message.setSubject(subject);
        message.setText(content);

        javaMailSenderImpl.send(message);
        return true;
    }

    /** 静态方法入口 */
    public static boolean sendHtmlMail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String html) throws MessagingException {

        ensureInitialized();
        return emailSenderUtil.doSendHtmlMail(to, cc, bcc, subject, html);
    }

    /** 实例方法 */
    private boolean doSendHtmlMail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String html) throws MessagingException {

        MimeMessage mimeMessage = javaMailSenderImpl.createMimeMessage();
        getMimeMessage(mimeMessage, to, cc, bcc, subject, html, true);
        javaMailSenderImpl.send(mimeMessage);
        return true;
    }

    /** 静态方法入口 */
    public static boolean sendFilesMail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String content,
            boolean isHtml,
            List<Map<String, String>> list) throws MessagingException, UnsupportedEncodingException {

        ensureInitialized();
        return emailSenderUtil.doSendFilesMail(to, cc, bcc, subject, content, isHtml, list);
    }

    /** 实例方法 */
    private boolean doSendFilesMail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String content,
            boolean isHtml,
            List<Map<String, String>> list) throws MessagingException, UnsupportedEncodingException {

        MimeMessage mimeMessage = javaMailSenderImpl.createMimeMessage();
        javaMailSenderImpl.send(
                getAttachment(mimeMessage, to, cc, bcc, subject, content, isHtml, list));
        return true;
    }

    /** 静态方法入口 */
    public static boolean sendTemplateMail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String template,
            Map<String, Object> map) throws MessagingException {

        ensureInitialized();
        return emailSenderUtil.doSendTemplateMail(to, cc, bcc, subject, template, map);
    }

    /** 实例方法 */
    private boolean doSendTemplateMail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String template,
            Map<String, Object> map) throws MessagingException {

        MimeMessage mimeMessage = javaMailSenderImpl.createMimeMessage();
        Context context = new Context();
        String html = getTemplateContent(template, map, context);

        getMimeMessage(mimeMessage, to, cc, bcc, subject, html, true);
        javaMailSenderImpl.send(mimeMessage);
        return true;
    }

    /** 静态方法入口 */
    public static boolean sendTemplateFileMail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String template,
            Map<String, Object> map,
            String fileName,
            String filePath) throws MessagingException, UnsupportedEncodingException {

        ensureInitialized();
        return emailSenderUtil.doSendTemplateFileMail(to, cc, bcc, subject, template, map, fileName, filePath);
    }

    /** 实例方法 */
    private boolean doSendTemplateFileMail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String template,
            Map<String, Object> map,
            String fileName,
            String filePath) throws MessagingException, UnsupportedEncodingException {

        MimeMessage mimeMessage = javaMailSenderImpl.createMimeMessage();
        Context context = new Context();
        String html = getTemplateContent(template, map, context);

        MimeMessageHelper messageHelper =
                getMimeMessage(mimeMessage, to, cc, bcc, subject, html, true);

        FileDataSource dataSource = new FileDataSource(new File(filePath));
        if (!StringUtils.hasText(fileName)) {
            fileName = dataSource.getName();
        }

        messageHelper.addAttachment(
                MimeUtility.encodeWord(fileName, StandardCharsets.UTF_8.name(), "Q"),
                dataSource
        );

        javaMailSenderImpl.send(mimeMessage);
        return true;
    }

    /** 静态方法入口 */
    public static boolean sendTemplateFilesMail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String template,
            Map<String, Object> map,
            List<Map<String, String>> list) throws MessagingException, UnsupportedEncodingException {

        ensureInitialized();
        return emailSenderUtil.doSendTemplateFilesMail(to, cc, bcc, subject, template, map, list);
    }

    /** 实例方法 */
    private boolean doSendTemplateFilesMail(
            String[] to,
            String[] cc,
            String[] bcc,
            String subject,
            String template,
            Map<String, Object> map,
            List<Map<String, String>> list) throws MessagingException, UnsupportedEncodingException {

        MimeMessage mimeMessage = javaMailSenderImpl.createMimeMessage();
        Context context = new Context();
        String html = getTemplateContent(template, map, context);

        javaMailSenderImpl.send(
                getAttachment(mimeMessage, to, cc, bcc, subject, html, true, list));
        return true;
    }
}
