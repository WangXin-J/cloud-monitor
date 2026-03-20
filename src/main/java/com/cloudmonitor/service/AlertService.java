package com.cloudmonitor.service;

import com.cloudmonitor.entity.AlertConfigEntity;
import com.cloudmonitor.entity.AlertHistoryEntity;
import com.cloudmonitor.model.SystemMetrics;
import com.cloudmonitor.model.DiskMetrics;
import com.cloudmonitor.model.NetworkMetrics;
import com.cloudmonitor.repository.AlertConfigRepository;
import com.cloudmonitor.repository.AlertHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class AlertService {
    
    private static final Logger logger = LoggerFactory.getLogger(AlertService.class);
    
    @Autowired
    private AlertConfigRepository alertConfigRepository;
    
    @Autowired
    private AlertHistoryRepository alertHistoryRepository;
    
    @Autowired
    private MailService mailService;
    
    @Autowired
    private WeChatService weChatService;
    
    /**
     * 检查系统指标告警
     */
    public void checkSystemAlerts(SystemMetrics metrics) {
        try {
            List<AlertConfigEntity> alertConfigs = alertConfigRepository.findByMetricTypeAndEnabledTrue("CPU");
            alertConfigs.addAll(alertConfigRepository.findByMetricTypeAndEnabledTrue("MEMORY"));
            
            for (AlertConfigEntity config : alertConfigs) {
                checkAlertCondition(config, metrics);
            }
        } catch (Exception e) {
            logger.error("检查系统指标告警失败", e);
        }
    }
    
    /**
     * 检查磁盘指标告警
     */
    public void checkDiskAlerts(List<DiskMetrics> diskMetrics) {
        try {
            List<AlertConfigEntity> alertConfigs = alertConfigRepository.findByMetricTypeAndEnabledTrue("DISK");
            
            for (DiskMetrics disk : diskMetrics) {
                for (AlertConfigEntity config : alertConfigs) {
                    checkDiskAlertCondition(config, disk);
                }
            }
        } catch (Exception e) {
            logger.error("检查磁盘指标告警失败", e);
        }
    }
    
    /**
     * 检查网络指标告警
     */
    public void checkNetworkAlerts(List<NetworkMetrics> networkMetrics) {
        try {
            List<AlertConfigEntity> alertConfigs = alertConfigRepository.findByMetricTypeAndEnabledTrue("NETWORK");
            
            for (NetworkMetrics network : networkMetrics) {
                for (AlertConfigEntity config : alertConfigs) {
                    checkNetworkAlertCondition(config, network);
                }
            }
        } catch (Exception e) {
            logger.error("检查网络指标告警失败", e);
        }
    }
    
    /**
     * 检查告警条件（系统指标）
     */
    private void checkAlertCondition(AlertConfigEntity config, SystemMetrics metrics) {
        try {
            double actualValue = 0.0;
            String metricName = "";
            
            switch (config.getMetricType()) {
                case "CPU":
                    actualValue = metrics.getCpuUsage();
                    metricName = "CPU使用率";
                    break;
                case "MEMORY":
                    actualValue = metrics.getMemoryUsage();
                    metricName = "内存使用率";
                    break;
                default:
                    return;
            }
            
            boolean shouldAlert = evaluateCondition(actualValue, config.getThreshold(), config.getOperator());
            
            if (shouldAlert) {
                createAlert(config, actualValue, metricName);
            }
            
        } catch (Exception e) {
            logger.error("检查告警条件失败", e);
        }
    }
    
    /**
     * 检查磁盘告警条件
     */
    private void checkDiskAlertCondition(AlertConfigEntity config, DiskMetrics diskMetrics) {
        try {
            double actualValue = diskMetrics.getUsage();
            String metricName = "磁盘使用率(" + diskMetrics.getMountPoint() + ")";
            
            boolean shouldAlert = evaluateCondition(actualValue, config.getThreshold(), config.getOperator());
            
            if (shouldAlert) {
                createAlert(config, actualValue, metricName);
            }
            
        } catch (Exception e) {
            logger.error("检查磁盘告警条件失败", e);
        }
    }
    
    /**
     * 检查网络告警条件
     */
    private void checkNetworkAlertCondition(AlertConfigEntity config, NetworkMetrics networkMetrics) {
        try {
            // 这里可以根据实际需求检查网络指标
            // 例如：检查错误包数、丢包数等
            double actualValue = networkMetrics.getRxErrors() + networkMetrics.getTxErrors();
            String metricName = "网络错误数(" + networkMetrics.getInterfaceName() + ")";
            
            boolean shouldAlert = evaluateCondition(actualValue, config.getThreshold(), config.getOperator());
            
            if (shouldAlert) {
                createAlert(config, actualValue, metricName);
            }
            
        } catch (Exception e) {
            logger.error("检查网络告警条件失败", e);
        }
    }
    
    /**
     * 评估告警条件
     */
    private boolean evaluateCondition(double actualValue, double threshold, String operator) {
        switch (operator) {
            case ">":
                return actualValue > threshold;
            case "<":
                return actualValue < threshold;
            case ">=":
                return actualValue >= threshold;
            case "<=":
                return actualValue <= threshold;
            case "==":
                return actualValue == threshold;
            default:
                return false;
        }
    }
    
    /**
     * 创建告警
     */
    @Async
    private void createAlert(AlertConfigEntity config, double actualValue, String metricName) {
        try {
            // 检查是否已经存在活跃的相同告警
            boolean exists = alertHistoryRepository.existsByAlertConfigIdAndStatus(config.getId(), "ACTIVE");
            if (exists) {
                logger.debug("已存在相同类型的活跃告警，跳过创建");
                return;
            }
            
            // 创建告警历史记录
            AlertHistoryEntity alertHistory = new AlertHistoryEntity();
            alertHistory.setAlertConfigId(config.getId());
            alertHistory.setMetricType(config.getMetricType());
            alertHistory.setThreshold(config.getThreshold());
            alertHistory.setActualValue(actualValue);
            alertHistory.setAlertLevel(config.getAlertLevel());
            alertHistory.setStatus("ACTIVE");
            alertHistory.setCreatedTime(LocalDateTime.now());
            
            // 生成告警消息
            String message = String.format("告警：%s %.1f%s %s %.1f%s (当前值: %.1f%s)",
                metricName,
                actualValue,
                "%",
                config.getOperator(),
                config.getThreshold(),
                "%",
                actualValue,
                "%"
            );
            alertHistory.setMessage(message);
            
            alertHistoryRepository.save(alertHistory);
            
            logger.warn("创建告警: {}", message);
            
            // 发送通知
            sendAlertNotification(config, message);
            
        } catch (Exception e) {
            logger.error("创建告警失败", e);
        }
    }
    
    /**
     * 发送告警通知
     */
    @Async
    private void sendAlertNotification(AlertConfigEntity config, String message) {
        try {
            // 发送邮件通知
            if (config.getEmailRecipients() != null && !config.getEmailRecipients().isEmpty()) {
                mailService.sendAlertEmail(config.getEmailRecipients(), config.getAlertLevel(), message);
            }
            
            // 发送微信通知
            if (config.getWechatRecipients() != null && !config.getWechatRecipients().isEmpty()) {
                weChatService.sendAlertMessage(config.getWechatRecipients(), config.getAlertLevel(), message);
            }
            
        } catch (Exception e) {
            logger.error("发送告警通知失败", e);
        }
    }
    
    /**
     * 解决告警
     */
    public void resolveAlert(Long alertId) {
        try {
            AlertHistoryEntity alert = alertHistoryRepository.findById(alertId).orElse(null);
            if (alert != null && "ACTIVE".equals(alert.getStatus())) {
                alert.setStatus("RESOLVED");
                alert.setResolvedTime(LocalDateTime.now());
                alertHistoryRepository.save(alert);
                
                logger.info("告警已解决: ID={}", alertId);
            }
        } catch (Exception e) {
            logger.error("解决告警失败", e);
        }
    }
    
    /**
     * 获取活跃告警数量
     */
    public long getActiveAlertCount() {
        return alertHistoryRepository.countByStatus("ACTIVE");
    }
    
    /**
     * 获取告警统计
     */
    public Map<String, Object> getAlertStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        statistics.put("totalAlerts", alertHistoryRepository.count());
        statistics.put("activeAlerts", alertHistoryRepository.countByStatus("ACTIVE"));
        statistics.put("resolvedAlerts", alertHistoryRepository.countByStatus("RESOLVED"));
        
        // 按级别统计
        statistics.put("criticalAlerts", alertHistoryRepository.countByAlertLevel("CRITICAL"));
        statistics.put("highAlerts", alertHistoryRepository.countByAlertLevel("HIGH"));
        statistics.put("mediumAlerts", alertHistoryRepository.countByAlertLevel("MEDIUM"));
        statistics.put("lowAlerts", alertHistoryRepository.countByAlertLevel("LOW"));
        
        return statistics;
    }
}