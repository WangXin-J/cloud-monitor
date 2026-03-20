package com.cloudmonitor.model;

import java.time.LocalDateTime;

public class NetworkMetrics {
    private String interfaceName;
    private Double rxBytes;
    private Double txBytes;
    private Double rxPackets;
    private Double txPackets;
    private Double rxErrors;
    private Double txErrors;
    private Double rxDrop;
    private Double txDrop;
    private LocalDateTime timestamp;

    public NetworkMetrics() {
        this.timestamp = LocalDateTime.now();
    }

    public NetworkMetrics(String interfaceName, Double rxBytes, Double txBytes, 
                         Double rxPackets, Double txPackets, Double rxErrors, 
                         Double txErrors, Double rxDrop, Double txDrop) {
        this.interfaceName = interfaceName;
        this.rxBytes = rxBytes;
        this.txBytes = txBytes;
        this.rxPackets = rxPackets;
        this.txPackets = txPackets;
        this.rxErrors = rxErrors;
        this.txErrors = txErrors;
        this.rxDrop = rxDrop;
        this.txDrop = txDrop;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public String getInterfaceName() {
        return interfaceName;
    }

    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

    public Double getRxBytes() {
        return rxBytes;
    }

    public void setRxBytes(Double rxBytes) {
        this.rxBytes = rxBytes;
    }

    public Double getTxBytes() {
        return txBytes;
    }

    public void setTxBytes(Double txBytes) {
        this.txBytes = txBytes;
    }

    public Double getRxPackets() {
        return rxPackets;
    }

    public void setRxPackets(Double rxPackets) {
        this.rxPackets = rxPackets;
    }

    public Double getTxPackets() {
        return txPackets;
    }

    public void setTxPackets(Double txPackets) {
        this.txPackets = txPackets;
    }

    public Double getRxErrors() {
        return rxErrors;
    }

    public void setRxErrors(Double rxErrors) {
        this.rxErrors = rxErrors;
    }

    public Double getTxErrors() {
        return txErrors;
    }

    public void setTxErrors(Double txErrors) {
        this.txErrors = txErrors;
    }

    public Double getRxDrop() {
        return rxDrop;
    }

    public void setRxDrop(Double rxDrop) {
        this.rxDrop = rxDrop;
    }

    public Double getTxDrop() {
        return txDrop;
    }

    public void setTxDrop(Double txDrop) {
        this.txDrop = txDrop;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "NetworkMetrics{" +
                "interfaceName='" + interfaceName + '\'' +
                ", rxBytes=" + rxBytes +
                ", txBytes=" + txBytes +
                ", rxPackets=" + rxPackets +
                ", txPackets=" + txPackets +
                ", rxErrors=" + rxErrors +
                ", txErrors=" + txErrors +
                ", rxDrop=" + rxDrop +
                ", txDrop=" + txDrop +
                ", timestamp=" + timestamp +
                '}';
    }
}