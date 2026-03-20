package com.cloudmonitor.service;

import com.cloudmonitor.model.ApiResponse;
import com.cloudmonitor.model.SystemMetrics;
import com.cloudmonitor.model.DiskMetrics;
import com.cloudmonitor.model.NetworkMetrics;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WebSocketService {
    
    private static final Logger logger = LoggerFactory.getLogger(WebSocketService.class);
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // 存储所有活跃的WebSocket会话
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    
    /**
     * 添加WebSocket会话
     */
    public void addSession(WebSocketSession session) {
        sessions.put(session.getId(), session);
        logger.info("WebSocket session added: {}", session.getId());
    }
    
    /**
     * 移除WebSocket会话
     */
    public void removeSession(WebSocketSession session) {
        sessions.remove(session.getId());
        logger.info("WebSocket session removed: {}", session.getId());
    }
    
    /**
     * 获取所有活跃的会话数
     */
    public int getActiveSessionCount() {
        return sessions.size();
    }
    
    /**
     * 广播系统指标数据
     */
    public void broadcastSystemMetrics(SystemMetrics metrics) {
        try {
            ApiResponse<SystemMetrics> response = ApiResponse.success("system_metrics", metrics);
            String message = objectMapper.writeValueAsString(response);
            broadcastMessage(message);
        } catch (Exception e) {
            logger.error("广播系统指标数据失败", e);
        }
    }
    
    /**
     * 广播磁盘指标数据
     */
    public void broadcastDiskMetrics(List<DiskMetrics> diskMetrics) {
        try {
            ApiResponse<List<DiskMetrics>> response = ApiResponse.success("disk_metrics", diskMetrics);
            String message = objectMapper.writeValueAsString(response);
            broadcastMessage(message);
        } catch (Exception e) {
            logger.error("广播磁盘指标数据失败", e);
        }
    }
    
    /**
     * 广播网络指标数据
     */
    public void broadcastNetworkMetrics(List<NetworkMetrics> networkMetrics) {
        try {
            ApiResponse<List<NetworkMetrics>> response = ApiResponse.success("network_metrics", networkMetrics);
            String message = objectMapper.writeValueAsString(response);
            broadcastMessage(message);
        } catch (Exception e) {
            logger.error("广播网络指标数据失败", e);
        }
    }
    
    /**
     * 广播所有指标数据
     */
    public void broadcastAllMetrics(SystemMetrics systemMetrics, List<DiskMetrics> diskMetrics, List<NetworkMetrics> networkMetrics) {
        try {
            Map<String, Object> allMetrics = new HashMap<>();
            allMetrics.put("system", systemMetrics);
            allMetrics.put("disk", diskMetrics);
            allMetrics.put("network", networkMetrics);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success("all_metrics", allMetrics);
            String message = objectMapper.writeValueAsString(response);
            broadcastMessage(message);
        } catch (Exception e) {
            logger.error("广播所有指标数据失败", e);
        }
    }
    
    /**
     * 广播告警消息
     */
    public void broadcastAlert(String alertLevel, String message, String alertTime) {
        try {
            Map<String, Object> alertData = new HashMap<>();
            alertData.put("level", alertLevel);
            alertData.put("message", message);
            alertData.put("time", alertTime);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success("alert", alertData);
            String jsonMessage = objectMapper.writeValueAsString(response);
            broadcastMessage(jsonMessage);
        } catch (Exception e) {
            logger.error("广播告警消息失败", e);
        }
    }
    
    /**
     * 广播系统状态
     */
    public void broadcastSystemStatus(String status, String message, long timestamp) {
        try {
            Map<String, Object> statusData = new HashMap<>();
            statusData.put("status", status);
            statusData.put("message", message);
            statusData.put("timestamp", timestamp);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success("system_status", statusData);
            String jsonMessage = objectMapper.writeValueAsString(response);
            broadcastMessage(jsonMessage);
        } catch (Exception e) {
            logger.error("广播系统状态失败", e);
        }
    }
    
    /**
     * 广播消息给所有会话
     */
    private void broadcastMessage(String message) {
        List<WebSocketSession> closedSessions = new ArrayList<>();
        
        for (WebSocketSession session : sessions.values()) {
            try {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(message));
                } else {
                    closedSessions.add(session);
                }
            } catch (IOException e) {
                logger.error("发送WebSocket消息失败: {}", session.getId(), e);
                closedSessions.add(session);
            }
        }
        
        // 移除关闭的会话
        for (WebSocketSession session : closedSessions) {
            sessions.remove(session.getId());
        }
    }
    
    /**
     * 发送消息给指定会话
     */
    public void sendMessageToSession(String sessionId, String message) {
        WebSocketSession session = sessions.get(sessionId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (IOException e) {
                logger.error("发送WebSocket消息失败: {}", sessionId, e);
                sessions.remove(sessionId);
            }
        }
    }
    
    /**
     * 获取会话列表
     */
    public List<Map<String, Object>> getSessionList() {
        List<Map<String, Object>> sessionList = new ArrayList<>();
        
        for (WebSocketSession session : sessions.values()) {
            Map<String, Object> sessionInfo = new HashMap<>();
            sessionInfo.put("sessionId", session.getId());
            sessionInfo.put("open", session.isOpen());
            sessionInfo.put("uri", session.getUri());
            sessionInfo.put("remoteAddress", session.getRemoteAddress());
            sessionList.add(sessionInfo);
        }
        
        return sessionList;
    }
    
    /**
     * 清理所有会话
     */
    public void clearAllSessions() {
        sessions.clear();
        logger.info("所有WebSocket会话已清理");
    }
    
    /**
     * 发送心跳消息
     */
    public void sendHeartbeat() {
        try {
            ApiResponse<String> response = ApiResponse.success("heartbeat", "ping");
            String message = objectMapper.writeValueAsString(response);
            broadcastMessage(message);
        } catch (Exception e) {
            logger.error("发送心跳消息失败", e);
        }
    }
}