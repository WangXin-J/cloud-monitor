package com.cloudmonitor.model;

public class AlertConfig {
    private Long id;
    private String metricType;  // CPU, MEMORY, DISK, NETWORK
    private Double threshold;  // 阈值
    private String operator;     // >, <, >=, <=, ==
    private String alertLevel;   // LOW, MEDIUM, HIGH, CRITICAL
    private Boolean enabled;
    private String description;
    private String emailRecipients;  // 邮件接收人，多个用逗号分隔
    private String wechatRecipients; // 微信接收人，多个用逗号分隔

    public AlertConfig() {}

    public AlertConfig(String metricType, Double threshold, String operator, 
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

    @Override
    public String toString() {
        return "AlertConfig{" +
                "id=" + id +
                ", metricType='" + metricType + '\'' +
                ", threshold=" + threshold +
                ", operator='" + operator + '\'' +
                ", alertLevel='" + alertLevel + '\'' +
                ", enabled=" + enabled +
                ", description='" + description + '\'' +
                ", emailRecipients='" + emailRecipients + '\'' +
                ", wechatRecipients='" + wechatRecipients + '\'' +
                '}';
    }
}