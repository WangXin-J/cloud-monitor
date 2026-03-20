package com.cloudmonitor.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_metrics")
public class SystemMetricsEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "cpu_usage", nullable = false)
    private Double cpuUsage;
    
    @Column(name = "memory_usage", nullable = false)
    private Double memoryUsage;
    
    @Column(name = "memory_total", nullable = false)
    private Double memoryTotal;
    
    @Column(name = "memory_used", nullable = false)
    private Double memoryUsed;
    
    @Column(name = "memory_free", nullable = false)
    private Double memoryFree;
    
    @Column(name = "process_count", nullable = false)
    private Integer processCount;
    
    @Column(name = "thread_count", nullable = false)
    private Integer threadCount;
    
    @Column(name = "load_average", nullable = false)
    private Double loadAverage;
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    public SystemMetricsEntity() {}

    public SystemMetricsEntity(Double cpuUsage, Double memoryUsage, Double memoryTotal, 
                              Double memoryUsed, Double memoryFree, Integer processCount, 
                              Integer threadCount, Double loadAverage) {
        this.cpuUsage = cpuUsage;
        this.memoryUsage = memoryUsage;
        this.memoryTotal = memoryTotal;
        this.memoryUsed = memoryUsed;
        this.memoryFree = memoryFree;
        this.processCount = processCount;
        this.threadCount = threadCount;
        this.loadAverage = loadAverage;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(Double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public Double getMemoryUsage() {
        return memoryUsage;
    }

    public void setMemoryUsage(Double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }

    public Double getMemoryTotal() {
        return memoryTotal;
    }

    public void setMemoryTotal(Double memoryTotal) {
        this.memoryTotal = memoryTotal;
    }

    public Double getMemoryUsed() {
        return memoryUsed;
    }

    public void setMemoryUsed(Double memoryUsed) {
        this.memoryUsed = memoryUsed;
    }

    public Double getMemoryFree() {
        return memoryFree;
    }

    public void setMemoryFree(Double memoryFree) {
        this.memoryFree = memoryFree;
    }

    public Integer getProcessCount() {
        return processCount;
    }

    public void setProcessCount(Integer processCount) {
        this.processCount = processCount;
    }

    public Integer getThreadCount() {
        return threadCount;
    }

    public void setThreadCount(Integer threadCount) {
        this.threadCount = threadCount;
    }

    public Double getLoadAverage() {
        return loadAverage;
    }

    public void setLoadAverage(Double loadAverage) {
        this.loadAverage = loadAverage;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "SystemMetricsEntity{" +
                "id=" + id +
                ", cpuUsage=" + cpuUsage +
                ", memoryUsage=" + memoryUsage +
                ", memoryTotal=" + memoryTotal +
                ", memoryUsed=" + memoryUsed +
                ", memoryFree=" + memoryFree +
                ", processCount=" + processCount +
                ", threadCount=" + threadCount +
                ", loadAverage=" + loadAverage +
                ", timestamp=" + timestamp +
                '}';
    }
}