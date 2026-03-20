package com.cloudmonitor.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alert_history")
public class AlertHistoryEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "alert_config_id", nullable = false)
    private Long alertConfigId;
    
    @Column(name = "metric_type", nullable = false, length = 20)
    private String metricType;
    
    @Column(name = "threshold", nullable = false)
    private Double threshold;
    
    @Column(name = "actual_value", nullable = false)
    private Double actualValue;
    
    @Column(name = "alert_level", nullable = false, length = 20)
    private String alertLevel;
    
    @Column(name = "message", columnDefinition = "TEXT")
    private String message;
    
    @Column(name = "status", nullable = false, length = 20)
    private String status;  // ACTIVE, RESOLVED
    
    @Column(name = "created_time", nullable = false)
    private LocalDateTime createdTime;
    
    @Column(name = "resolved_time")
    private LocalDateTime resolvedTime;

    public AlertHistoryEntity() {}

    public AlertHistoryEntity(Long alertConfigId, String metricType, Double threshold, 
                            Double actualValue, String alertLevel, String message, String status) {
        this.alertConfigId = alertConfigId;
        this.metricType = metricType;
        this.threshold = threshold;
        this.actualValue = actualValue;
        this.alertLevel = alertLevel;
        this.message = message;
        this.status = status;
        this.createdTime = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAlertConfigId() {
        return alertConfigId;
    }

    public void setAlertConfigId(Long alertConfigId) {
        this.alertConfigId = alertConfigId;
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

    public Double getActualValue() {
        return actualValue;
    }

    public void setActualValue(Double actualValue) {
        this.actualValue = actualValue;
    }

    public String getAlertLevel() {
        return alertLevel;
    }

    public void setAlertLevel(String alertLevel) {
        this.alertLevel = alertLevel;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }

    public LocalDateTime getResolvedTime() {
        return resolvedTime;
    }

    public void setResolvedTime(LocalDateTime resolvedTime) {
        this.resolvedTime = resolvedTime;
    }

    @Override
    public String toString() {
        return "AlertHistoryEntity{" +
                "id=" + id +
                ", alertConfigId=" + alertConfigId +
                ", metricType='" + metricType + '\'' +
                ", threshold=" + threshold +
                ", actualValue=" + actualValue +
                ", alertLevel='" + alertLevel + '\'' +
                ", message='" + message + '\'' +
                ", status='" + status + '\'' +
                ", createdTime=" + createdTime +
                ", resolvedTime=" + resolvedTime +
                '}';
    }
}