package com.cloudmonitor.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alert_config")
public class AlertConfigEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "metric_type", nullable = false, length = 20)
    private String metricType;  // CPU, MEMORY, DISK, NETWORK
    
    @Column(name = "threshold", nullable = false)
    private Double threshold;  // 阈值
    
    @Column(name = "operator", nullable = false, length = 10)
    private String operator;     // >, <, >=, <=, ==
    
    @Column(name = "alert_level", nullable = false, length = 20)
    private String alertLevel;   // LOW, MEDIUM, HIGH, CRITICAL
    
    @Column(name = "enabled", nullable = false)
    private Boolean enabled;
    
    @Column(name = "description", length = 200)
    private String description;
    
    @Column(name = "email_recipients", length = 500)
    private String emailRecipients;  // 邮件接收人，多个用逗号分隔
    
    @Column(name = "wechat_recipients", length = 500)
    private String wechatRecipients; // 微信接收人，多个用逗号分隔
    
    @Column(name = "created_time", nullable = false)
    private LocalDateTime createdTime;
    
    @Column(name = "updated_time", nullable = false)
    private LocalDateTime updatedTime;

    @PrePersist
    protected void onCreate() {
        createdTime = LocalDateTime.now();
        updatedTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedTime = LocalDateTime.now();
    }

    public AlertConfigEntity() {}

    public AlertConfigEntity(String metricType, Double threshold, String operator, 
                           String alertLevel, Boolean enabled, String description) {
        this.metricType = metricType;
        this.threshold = threshold;
        this.operator = operator;
        this.alertLevel = alertLevel;
        this.enabled = enabled;
        this.description = description;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMetricType() {
        return metricType;
    }

    public void setMetricType(String metricType) {
        this.metricType = metricType;
    }

    public Double getThreshold() {
        return threshold;
    }

    public void setThreshold(Double threshold) {
        this.threshold = threshold;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getAlertLevel() {
        return alertLevel;
    }

    public void setAlertLevel(String alertLevel) {
        this.alertLevel = alertLevel;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEmailRecipients() {
        return emailRecipients;
    }

    public void setEmailRecipients(String emailRecipients) {
        this.emailRecipients = emailRecipients;
    }

    public String getWechatRecipients() {
        return wechatRecipients;
    }

    public void setWechatRecipients(String wechatRecipients) {
        this.wechatRecipients = wechatRecipients;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }

    @Override
    public String toString() {
        return "AlertConfigEntity{" +
                "id=" + id +
                ", metricType='" + metricType + '\'' +
                ", threshold=" + threshold +
                ", operator='" + operator + '\'' +
                ", alertLevel='" + alertLevel + '\'' +
                ", enabled=" + enabled +
                ", description='" + description + '\'' +
                ", emailRecipients='" + emailRecipients + '\'' +
                ", wechatRecipients='" + wechatRecipients + '\'' +
                ", createdTime=" + createdTime +
                ", updatedTime=" + updatedTime +
                '}';
    }
}