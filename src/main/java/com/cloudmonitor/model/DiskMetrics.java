package com.cloudmonitor.model;

import java.time.LocalDateTime;

public class DiskMetrics {
    private String filesystem;
    private Double size;
    private Double used;
    private Double available;
    private Double usage;
    private String mountPoint;
    private LocalDateTime timestamp;

    public DiskMetrics() {
        this.timestamp = LocalDateTime.now();
    }

    public DiskMetrics(String filesystem, Double size, Double used, Double available, 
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
        return "DiskMetrics{" +
                "filesystem='" + filesystem + '\'' +
                ", size=" + size +
                ", used=" + used +
                ", available=" + available +
                ", usage=" + usage +
                ", mountPoint='" + mountPoint + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}