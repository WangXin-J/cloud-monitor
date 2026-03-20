package com.cloudmonitor.controller;

import com.cloudmonitor.entity.AlertConfigEntity;
import com.cloudmonitor.entity.AlertHistoryEntity;
import com.cloudmonitor.model.ApiResponse;
import com.cloudmonitor.service.AlertService;
import com.cloudmonitor.service.MailService;
import com.cloudmonitor.service.WeChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    
    private static final Logger logger = LoggerFactory.getLogger(AlertController.class);
    
    @Autowired
    private AlertService alertService;
    
    @Autowired
    private MailService mailService;
    
    @Autowired
    private WeChatService weChatService;
    
    /**
     * 获取活跃告警数量
     */
    @GetMapping("/active/count")
    public ApiResponse<Long> getActiveAlertCount() {
        try {
            long count = alertService.getActiveAlertCount();
            logger.info("获取活跃告警数量: {}", count);
            return ApiResponse.success("活跃告警数量获取成功", count);
        } catch (Exception e) {
            logger.error("获取活跃告警数量失败", e);
            return ApiResponse.error("获取活跃告警数量失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取告警统计
     */
    @GetMapping("/statistics")
    public ApiResponse<Map<String, Object>> getAlertStatistics() {
        try {
            Map<String, Object> statistics = alertService.getAlertStatistics();
            logger.info("获取告警统计成功");
            return ApiResponse.success("告警统计获取成功", statistics);
        } catch (Exception e) {
            logger.error("获取告警统计失败", e);
            return ApiResponse.error("获取告警统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 发送测试邮件
     */
    @PostMapping("/test/email")
    public ApiResponse<Boolean> sendTestEmail(@RequestParam String email) {
        try {
            boolean result = mailService.sendTestEmail(email);
            if (result) {
                logger.info("测试邮件发送成功: {}", email);
                return ApiResponse.success("测试邮件发送成功", true);
            } else {
                logger.warn("测试邮件发送失败: {}", email);
                return ApiResponse.error("测试邮件发送失败");
            }
        } catch (Exception e) {
            logger.error("发送测试邮件失败", e);
            return ApiResponse.error("发送测试邮件失败: " + e.getMessage());
        }
    }
    
    /**
     * 发送测试微信消息
     */
    @PostMapping("/test/wechat")
    public ApiResponse<Boolean> sendTestWeChat(@RequestParam String userId) {
        try {
            boolean result = weChatService.sendTestMessage(userId);
            if (result) {
                logger.info("测试微信消息发送成功: {}", userId);
                return ApiResponse.success("测试微信消息发送成功", true);
            } else {
                logger.warn("测试微信消息发送失败: {}", userId);
                return ApiResponse.error("测试微信消息发送失败");
            }
        } catch (Exception e) {
            logger.error("发送测试微信消息失败", e);
            return ApiResponse.error("发送测试微信消息失败: " + e.getMessage());
        }
    }
    
    /**
     * 解决告警
     */
    @PutMapping("/{alertId}/resolve")
    public ApiResponse<Boolean> resolveAlert(@PathVariable Long alertId) {
        try {
            alertService.resolveAlert(alertId);
            logger.info("告警已解决: ID={}", alertId);
            return ApiResponse.success("告警已解决", true);
        } catch (Exception e) {
            logger.error("解决告警失败", e);
            return ApiResponse.error("解决告警失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量解决告警
     */
    @PutMapping("/resolve")
    public ApiResponse<Boolean> resolveAlerts(@RequestBody List<Long> alertIds) {
        try {
            for (Long alertId : alertIds) {
                alertService.resolveAlert(alertId);
            }
            logger.info("批量解决告警成功，数量: {}", alertIds.size());
            return ApiResponse.success("批量解决告警成功", true);
        } catch (Exception e) {
            logger.error("批量解决告警失败", e);
            return ApiResponse.error("批量解决告警失败: " + e.getMessage());
        }
    }
}