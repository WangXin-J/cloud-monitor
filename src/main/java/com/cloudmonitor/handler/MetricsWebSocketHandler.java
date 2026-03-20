package com.cloudmonitor.handler;

import com.cloudmonitor.model.ApiResponse;
import com.cloudmonitor.model.SystemMetrics;
import com.cloudmonitor.model.DiskMetrics;
import com.cloudmonitor.model.NetworkMetrics;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Component
public class MetricsWebSocketHandler extends TextWebSocketHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(MetricsWebSocketHandler.class);
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private ScheduledExecutorService scheduledExecutorService;
    
    // 存储WebSocket会话和对应的定时任务
    private final Map<WebSocketSession, ScheduledFuture<?>> sessionTasks = new ConcurrentHashMap<>();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        logger.info("WebSocket connection established: {}", session.getId());
        
        // 启动定时推送任务
        ScheduledFuture<?> task = scheduledExecutorService.scheduleAtFixedRate(() -> {
            try {
                if (session.isOpen()) {
                    pushMetricsData(session);
                }
            } catch (Exception e) {
                logger.error("推送指标数据失败", e);
            }
        }, 0, 5, TimeUnit.SECONDS); // 每5秒推送一次
        
        sessionTasks.put(session, task);
        
        // 发送连接成功消息
        ApiResponse<String> response = ApiResponse.success("WebSocket连接成功");
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        logger.debug("收到WebSocket消息: {}", payload);
        
        try {
            // 解析消息类型
            Map<String, Object> request = objectMapper.readValue(payload, Map.class);
            String type = (String) request.get("type");
            
            switch (type) {
                case "GET_SYSTEM_METRICS":
                    sendSystemMetrics(session);
                    break;
                case "GET_DISK_METRICS":
                    sendDiskMetrics(session);
                    break;
                case "GET_NETWORK_METRICS":
                    sendNetworkMetrics(session);
                    break;
                case "GET_ALL_METRICS":
                    sendAllMetrics(session);
                    break;
                default:
                    sendErrorResponse(session, "未知的消息类型: " + type);
            }
        } catch (Exception e) {
            logger.error("处理WebSocket消息失败", e);
            sendErrorResponse(session, "处理消息失败: " + e.getMessage());
        }
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        logger.info("WebSocket连接关闭: {}, 状态: {}", session.getId(), status);
        
        // 取消定时任务
        ScheduledFuture<?> task = sessionTasks.remove(session);
        if (task != null) {
            task.cancel(false);
        }
    }
    
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        logger.error("WebSocket传输错误: {}", session.getId(), exception);
        session.close(CloseStatus.SERVER_ERROR);
    }
    
    /**
     * 定时推送指标数据
     */
    private void pushMetricsData(WebSocketSession session) {
        try {
            if (!session.isOpen()) {
                return;
            }
            
            // 这里可以调用MetricsService获取最新的指标数据
            // 为了演示，我们发送一个心跳消息
            ApiResponse<String> response = ApiResponse.success("heartbeat", "ping");
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
            
        } catch (Exception e) {
            logger.error("推送指标数据失败", e);
        }
    }
    
    /**
     * 发送系统指标
     */
    private void sendSystemMetrics(WebSocketSession session) throws IOException {
        // 这里应该调用MetricsCollectorService获取系统指标
        // 为了演示，我们创建一个模拟数据
        SystemMetrics metrics = new SystemMetrics();
        metrics.setCpuUsage(45.2);
        metrics.setMemoryUsage(67.8);
        metrics.setMemoryTotal(16.0);
        metrics.setMemoryUsed(10.8);
        metrics.setMemoryFree(5.2);
        metrics.setProcessCount(245);
        metrics.setThreadCount(1234);
        metrics.setLoadAverage(2.5);
        
        ApiResponse<SystemMetrics> response = ApiResponse.success("系统指标数据", metrics);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }
    
    /**
     * 发送磁盘指标
     */
    private void sendDiskMetrics(WebSocketSession session) throws IOException {
        // 模拟磁盘指标数据
        List<DiskMetrics> diskMetricsList = new ArrayList<>();
        DiskMetrics disk1 = new DiskMetrics("/dev/sda1", 100.0, 45.5, 54.5, 45.5, "/");
        DiskMetrics disk2 = new DiskMetrics("/dev/sda2", 500.0, 234.8, 265.2, 47.0, "/data");
        diskMetricsList.add(disk1);
        diskMetricsList.add(disk2);
        
        ApiResponse<List<DiskMetrics>> response = ApiResponse.success("磁盘指标数据", diskMetricsList);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }
    
    /**
     * 发送网络指标
     */
    private void sendNetworkMetrics(WebSocketSession session) throws IOException {
        // 模拟网络指标数据
        List<NetworkMetrics> networkMetricsList = new ArrayList<>();
        NetworkMetrics eth0 = new NetworkMetrics("eth0", 1024000.0, 2048000.0, 1500.0, 2000.0, 0.0, 0.0, 0.0, 0.0);
        NetworkMetrics eth1 = new NetworkMetrics("eth1", 512000.0, 1024000.0, 800.0, 1000.0, 0.0, 0.0, 0.0, 0.0);
        networkMetricsList.add(eth0);
        networkMetricsList.add(eth1);
        
        ApiResponse<List<NetworkMetrics>> response = ApiResponse.success("网络指标数据", networkMetricsList);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }
    
    /**
     * 发送所有指标
     */
    private void sendAllMetrics(WebSocketSession session) throws IOException {
        // 创建包含所有指标的响应
        Map<String, Object> allMetrics = new HashMap<>();
        
        // 系统指标
        SystemMetrics systemMetrics = new SystemMetrics();
        systemMetrics.setCpuUsage(45.2);
        systemMetrics.setMemoryUsage(67.8);
        systemMetrics.setMemoryTotal(16.0);
        systemMetrics.setMemoryUsed(10.8);
        systemMetrics.setMemoryFree(5.2);
        systemMetrics.setProcessCount(245);
        systemMetrics.setThreadCount(1234);
        systemMetrics.setLoadAverage(2.5);
        allMetrics.put("system", systemMetrics);
        
        // 磁盘指标
        List<DiskMetrics> diskMetricsList = new ArrayList<>();
        DiskMetrics disk1 = new DiskMetrics("/dev/sda1", 100.0, 45.5, 54.5, 45.5, "/");
        DiskMetrics disk2 = new DiskMetrics("/dev/sda2", 500.0, 234.8, 265.2, 47.0, "/data");
        diskMetricsList.add(disk1);
        diskMetricsList.add(disk2);
        allMetrics.put("disk", diskMetricsList);
        
        // 网络指标
        List<NetworkMetrics> networkMetricsList = new ArrayList<>();
        NetworkMetrics eth0 = new NetworkMetrics("eth0", 1024000.0, 2048000.0, 1500.0, 2000.0, 0.0, 0.0, 0.0, 0.0);
        NetworkMetrics eth1 = new NetworkMetrics("eth1", 512000.0, 1024000.0, 800.0, 1000.0, 0.0, 0.0, 0.0, 0.0);
        networkMetricsList.add(eth0);
        networkMetricsList.add(eth1);
        allMetrics.put("network", networkMetricsList);
        
        ApiResponse<Map<String, Object>> response = ApiResponse.success("所有指标数据", allMetrics);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }
    
    /**
     * 发送错误响应
     */
    private void sendErrorResponse(WebSocketSession session, String errorMessage) throws IOException {
        ApiResponse<String> response = ApiResponse.error(errorMessage);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }
}