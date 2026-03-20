package com.cloudmonitor.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "disk_metrics")
public class DiskMetricsEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "filesystem", nullable = false, length = 50)
    private String filesystem;
    
    @Column(name = "size_gb", nullable = false)
    private Double size;
    
    @Column(name = "used_gb", nullable = false)
    private Double used;
    
    @Column(name = "available_gb", nullable = false)
    private Double available;
    
    @Column(name = "usage_percent", nullable = false)
    private Double usage;
    
    @Column(name = "mount_point", nullable = false, length = 100)
    private String mountPoint;
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    public DiskMetricsEntity() {}

    public DiskMetricsEntity(String filesystem, Double size, Double used, Double available, 
                            Double usage, String mountPoint) {
        this.filesystem = filesystem;
        this.size = size;
        this.used = used;
        this.available = available;
        this.usage = usage;
        this.mountPoint = mountPoint;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFilesystem() {
        return filesystem;
    }

    public void setFilesystem(String filesystem) {
        this.filesystem = filesystem;
    }

    public Double getSize() {
        return size;
    }

    public void setSize(Double size) {
        this.size = size;
    }

    public Double getUsed() {
        return used;
    }

    public void setUsed(Double used) {
        this.used = used;
    }

    public Double getAvailable() {
        return available;
    }

    public void setAvailable(Double available) {
        this.available = available;
    }

    public Double getUsage() {
        return usage;
    }

    public void setUsage(Double usage) {
        this.usage = usage;
    }

    public String getMountPoint() {
        return mountPoint;
    }

    public void setMountPoint(String mountPoint) {
        this.mountPoint = mountPoint;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "DiskMetricsEntity{" +
                "id=" + id +
                ", filesystem='" + filesystem + '\'' +
                ", size=" + size +
                ", used=" + used +
                ", available=" + available +
                ", usage=" + usage +
                ", mountPoint='" + mountPoint + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}