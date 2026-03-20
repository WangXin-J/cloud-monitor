package com.cloudmonitor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class WeChatService {
    
    private static final Logger logger = LoggerFactory.getLogger(WeChatService.class);
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    @Value("${wechat.webhook.url:}")
    private String webhookUrl;
    
    @Value("${wechat.enabled:true}")
    private boolean wechatEnabled;
    
    @Async
    public void sendAlertMessage(String recipients, String alertLevel, String message) {
        try {
            if (!wechatEnabled) {
                logger.debug("WeChat notification disabled");
                return;
            }
            
            if (recipients == null || recipients.trim().isEmpty()) {
                logger.warn("WeChat recipients empty");
                return;
            }
            
            String[] toUsers = recipients.split(",");
            
            for (String user : toUsers) {
                sendWeChatMessage(user.trim(), alertLevel, message);
            }
            
            logger.info("WeChat alert message sent successfully");
            
        } catch (Exception e) {
            logger.error("Failed to send WeChat alert message", e);
        }
    }
    
    public boolean sendTestMessage(String toUser) {
        try {
            if (!wechatEnabled) {
                logger.debug("WeChat notification disabled");
                return false;
            }
            
            String content = "Cloud Monitor Test Message\n\n" +
                    "If you receive this message, your WeChat notification is working.\n\n" +
                    "Test Time: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            
            boolean result = sendWeChatTextMessage(toUser, content);
            
            if (result) {
                logger.info("WeChat test message sent successfully");
            } else {
                logger.warn("Failed to send WeChat test message");
            }
            
            return result;
            
        } catch (Exception e) {
            logger.error("Failed to send WeChat test message", e);
            return false;
        }
    }
    
    private void sendWeChatMessage(String toUser, String alertLevel, String message) {
        try {
            String content = buildWeChatAlertContent(alertLevel, message);
            sendWeChatTextMessage(toUser, content);
        } catch (Exception e) {
            logger.error("Failed to send WeChat message", e);
        }
    }
    
    private boolean sendWeChatTextMessage(String toUser, String content) {
        try {
            if (webhookUrl == null || webhookUrl.isEmpty()) {
                logger.warn("WeChat webhook URL not configured");
                return false;
            }
            
            Map<String, Object> message = new HashMap<>();
            message.put("msgtype", "text");
            
            Map<String, String> text = new HashMap<>();
            text.put("content", content);
            message.put("text", text);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(message, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, request, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                logger.debug("WeChat message sent successfully");
                return true;
            } else {
                logger.error("Failed to send WeChat message, status: {}", response.getStatusCode());
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Failed to send WeChat text message", e);
            return false;
        }
    }
    
    private String buildWeChatAlertContent(String alertLevel, String message) {
        String levelText = getAlertLevelText(alertLevel);
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        return String.format(
            "Cloud Monitor Alert %s\n\n" +
            "Alert Level: %s\n" +
            "Alert Content: %s\n" +
            "Alert Time: %s\n" +
            "Server: %s\n\n" +
            "Please handle this alert promptly to ensure system stability!",
            levelText,
            levelText,
            message,
            currentTime,
            getHostname()
        );
    }
    
    private String getAlertLevelText(String alertLevel) {
        switch (alertLevel.toUpperCase()) {
            case "CRITICAL":
                return "CRITICAL";
            case "HIGH":
                return "HIGH";
            case "MEDIUM":
                return "MEDIUM";
            case "LOW":
                return "LOW";
            default:
                return "UNKNOWN";
        }
    }
    
    private String getHostname() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "localhost";
        }
    }
}