package com.cloudmonitor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class MailService {
    
    private static final Logger logger = LoggerFactory.getLogger(MailService.class);
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    /**
     * 发送告警邮件
     */
    @Async
    public void sendAlertEmail(String recipients, String alertLevel, String message) {
        try {
            if (recipients == null || recipients.trim().isEmpty()) {
                logger.warn("邮件接收人为空，跳过发送");
                return;
            }
            
            String[] toEmails = recipients.split(",");
            String subject = buildAlertSubject(alertLevel);
            String content = buildAlertContent(alertLevel, message);
            
            sendHtmlEmail(toEmails, subject, content);
            
            logger.info("告警邮件发送成功，收件人: {}", recipients);
            
        } catch (Exception e) {
            logger.error("发送告警邮件失败", e);
        }
    }
    
    /**
     * 发送测试邮件
     */
    public boolean sendTestEmail(String toEmail) {
        try {
            String subject = "云监控系统 - 测试邮件";
            String content = "这是一封测试邮件，您的邮件配置正常工作。";
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(content);
            
            mailSender.send(message);
            
            logger.info("测试邮件发送成功，收件人: {}", toEmail);
            return true;
            
        } catch (Exception e) {
            logger.error("发送测试邮件失败", e);
            return false;
        }
    }
    
    /**
     * 发送HTML邮件
     */
    private void sendHtmlEmail(String[] toEmails, String subject, String content) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setFrom(fromEmail);
        helper.setTo(toEmails);
        helper.setSubject(subject);
        helper.setText(content, true);
        
        mailSender.send(message);
    }
    
    /**
     * 构建告警邮件主题
     */
    private String buildAlertSubject(String alertLevel) {
        String levelText = getAlertLevelText(alertLevel);
        return String.format("云监控系统 - %s告警通知", levelText);
    }
    
    /**
     * 构建告警邮件内容
     */
    private String buildAlertContent(String alertLevel, String message) {
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String levelText = getAlertLevelText(alertLevel);
        
        return String.format(
            "<html><body>" +
            "<h2>%s 级别告警</h2>" +
            "<p><strong>告警内容：</strong>%s</p>" +
            "<p><strong>告警级别：</strong>%s</p>" +
            "<p><strong>告警时间：</strong>%s</p>" +
            "<p><strong>服务器：</strong>%s</p>" +
            "<hr>" +
            "<p>请及时处理此告警，确保系统稳定运行！</p>" +
            "</body></html>",
            levelText,
            message,
            levelText,
            currentTime,
            getHostname()
        );
    }
    
    /**
     * 获取告警级别文本
     */
    private String getAlertLevelText(String alertLevel) {
        switch (alertLevel.toUpperCase()) {
            case "CRITICAL":
                return "严重";
            case "HIGH":
                return "高级";
            case "MEDIUM":
                return "中等";
            case "LOW":
                return "轻微";
            default:
                return "未知";
        }
    }
    
    /**
     * 获取主机名
     */
    private String getHostname() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "localhost";
        }
    }
}