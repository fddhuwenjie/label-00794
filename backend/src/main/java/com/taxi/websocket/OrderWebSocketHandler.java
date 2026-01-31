package com.taxi.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 订单WebSocket处理器
 * 用于实现乘客端和司机端的实时通信
 */
public class OrderWebSocketHandler extends TextWebSocketHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderWebSocketHandler.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    // 存储所有连接的会话，key为sessionId
    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    
    // 存储用户类型（passenger/driver）和对应的session
    private static final Map<String, WebSocketSession> passengerSessions = new ConcurrentHashMap<>();
    private static final Map<String, WebSocketSession> driverSessions = new ConcurrentHashMap<>();
    
    // 存储订单ID和相关的session
    private static final Map<Long, WebSocketSession> orderPassengerMap = new ConcurrentHashMap<>();
    private static final Map<Long, WebSocketSession> orderDriverMap = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String sessionId = session.getId();
        sessions.put(sessionId, session);
        logger.info("WebSocket连接建立: {}", sessionId);
        
        // 发送连接成功消息
        sendMessage(session, Map.of(
            "type", "connected",
            "sessionId", sessionId,
            "message", "WebSocket连接成功"
        ));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            String payload = message.getPayload();
            logger.info("收到消息: {}", payload);
            
            Map<String, Object> data = objectMapper.readValue(payload, Map.class);
            String type = (String) data.get("type");
            
            switch (type) {
                case "register":
                    handleRegister(session, data);
                    break;
                case "create_order":
                    handleCreateOrder(session, data);
                    break;
                case "subscribe_order":
                    handleSubscribeOrder(session, data);
                    break;
                case "accept_order":
                    handleAcceptOrder(session, data);
                    break;
                case "update_status":
                    handleUpdateStatus(session, data);
                    break;
                case "location_update":
                    handleLocationUpdate(session, data);
                    break;
                case "ping":
                    sendMessage(session, Map.of("type", "pong"));
                    break;
                default:
                    logger.warn("未知消息类型: {}", type);
            }
        } catch (Exception e) {
            logger.error("处理消息失败", e);
            sendMessage(session, Map.of(
                "type", "error",
                "message", "消息处理失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 处理用户注册（区分乘客和司机）
     */
    private void handleRegister(WebSocketSession session, Map<String, Object> data) {
        String role = (String) data.get("role"); // "passenger" or "driver"
        String oderId = data.get("userId") != null ? data.get("userId").toString() : session.getId();
        
        if ("passenger".equals(role)) {
            passengerSessions.put(oderId, session);
            logger.info("乘客注册: {}", oderId);
        } else if ("driver".equals(role)) {
            driverSessions.put(oderId, session);
            logger.info("司机注册: {}", oderId);
            
            // 通知司机有新订单（如果有待接订单）
            broadcastPendingOrders(session);
        }
        
        sendMessage(session, Map.of(
            "type", "registered",
            "role", role,
            "message", "注册成功"
        ));
    }
    
    /**
     * 处理乘客创建订单
     */
    private void handleCreateOrder(WebSocketSession session, Map<String, Object> data) {
        Long orderId = Long.parseLong(data.get("orderId").toString());
        
        // 关联订单和乘客session
        orderPassengerMap.put(orderId, session);
        
        // 广播给所有在线司机
        Map<String, Object> orderData = Map.of(
            "type", "new_order",
            "orderId", orderId,
            "startAddress", data.getOrDefault("startAddress", ""),
            "endAddress", data.getOrDefault("endAddress", ""),
            "estimatedFare", data.getOrDefault("estimatedFare", "0"),
            "passengerName", data.getOrDefault("passengerName", "乘客"),
            "distance", data.getOrDefault("distance", "1.0")
        );
        
        broadcastToDrivers(orderData);
        
        sendMessage(session, Map.of(
            "type", "order_created",
            "orderId", orderId,
            "message", "订单已创建，正在匹配司机..."
        ));
        
        logger.info("新订单创建: {}", orderId);
    }
    
    /**
     * 处理乘客订阅订单（用于已存在的订单）
     */
    private void handleSubscribeOrder(WebSocketSession session, Map<String, Object> data) {
        Long orderId = Long.parseLong(data.get("orderId").toString());
        
        // 关联订单和乘客session
        orderPassengerMap.put(orderId, session);
        
        sendMessage(session, Map.of(
            "type", "subscribed",
            "orderId", orderId,
            "message", "已订阅订单状态更新"
        ));
        
        logger.info("乘客订阅订单: {}", orderId);
    }
    
    /**
     * 处理司机接单
     */
    private void handleAcceptOrder(WebSocketSession session, Map<String, Object> data) {
        Long orderId = Long.parseLong(data.get("orderId").toString());
        String driverName = (String) data.getOrDefault("driverName", "司机");
        String plateNo = (String) data.getOrDefault("plateNo", "");
        
        // 关联订单和司机session
        orderDriverMap.put(orderId, session);
        
        // 通知乘客订单已被接受
        WebSocketSession passengerSession = orderPassengerMap.get(orderId);
        if (passengerSession != null && passengerSession.isOpen()) {
            sendMessage(passengerSession, Map.of(
                "type", "order_accepted",
                "orderId", orderId,
                "driverName", driverName,
                "plateNo", plateNo,
                "status", "ACCEPTED",
                "message", "司机已接单"
            ));
        }
        
        // 通知其他司机该订单已被接走
        broadcastToDrivers(Map.of(
            "type", "order_taken",
            "orderId", orderId,
            "message", "该订单已被其他司机接走"
        ));
        
        sendMessage(session, Map.of(
            "type", "accept_success",
            "orderId", orderId,
            "message", "接单成功"
        ));
        
        logger.info("订单 {} 已被司机 {} 接单", orderId, driverName);
    }
    
    /**
     * 处理订单状态更新
     */
    private void handleUpdateStatus(WebSocketSession session, Map<String, Object> data) {
        Long orderId = Long.parseLong(data.get("orderId").toString());
        String status = (String) data.get("status");
        String role = (String) data.getOrDefault("role", "driver");
        
        // 通知对方
        WebSocketSession targetSession = "driver".equals(role) 
            ? orderPassengerMap.get(orderId) 
            : orderDriverMap.get(orderId);
        
        if (targetSession != null && targetSession.isOpen()) {
            Map<String, Object> updateData = new ConcurrentHashMap<>(data);
            updateData.put("type", "status_update");
            sendMessage(targetSession, updateData);
        }
        
        // 确认消息
        sendMessage(session, Map.of(
            "type", "status_updated",
            "orderId", orderId,
            "status", status,
            "message", "状态已更新"
        ));
        
        logger.info("订单 {} 状态更新为: {}", orderId, status);
        
        // 如果订单完成，清理映射
        if ("COMPLETED".equals(status) || "CANCELLED".equals(status)) {
            orderPassengerMap.remove(orderId);
            orderDriverMap.remove(orderId);
        }
    }
    
    /**
     * 处理位置更新
     */
    private void handleLocationUpdate(WebSocketSession session, Map<String, Object> data) {
        Long orderId = data.get("orderId") != null 
            ? Long.parseLong(data.get("orderId").toString()) 
            : null;
        
        if (orderId != null) {
            // 发送给对应的乘客
            WebSocketSession passengerSession = orderPassengerMap.get(orderId);
            if (passengerSession != null && passengerSession.isOpen()) {
                sendMessage(passengerSession, Map.of(
                    "type", "driver_location",
                    "orderId", orderId,
                    "latitude", data.getOrDefault("latitude", 0),
                    "longitude", data.getOrDefault("longitude", 0)
                ));
            }
        }
    }
    
    /**
     * 广播待接订单给新连接的司机
     */
    private void broadcastPendingOrders(WebSocketSession session) {
        // 这里可以从数据库获取待接订单，暂时发送空列表
        sendMessage(session, Map.of(
            "type", "pending_orders",
            "orders", new Object[]{}
        ));
    }
    
    /**
     * 广播消息给所有在线司机
     */
    private void broadcastToDrivers(Map<String, Object> message) {
        for (WebSocketSession session : driverSessions.values()) {
            if (session.isOpen()) {
                sendMessage(session, message);
            }
        }
    }
    
    /**
     * 发送消息
     */
    private void sendMessage(WebSocketSession session, Map<String, Object> data) {
        try {
            if (session.isOpen()) {
                String json = objectMapper.writeValueAsString(data);
                session.sendMessage(new TextMessage(json));
            }
        } catch (IOException e) {
            logger.error("发送消息失败", e);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String sessionId = session.getId();
        sessions.remove(sessionId);
        
        // 清理相关映射
        passengerSessions.values().remove(session);
        driverSessions.values().remove(session);
        orderPassengerMap.values().remove(session);
        orderDriverMap.values().remove(session);
        
        logger.info("WebSocket连接关闭: {}, 状态: {}", sessionId, status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        logger.error("WebSocket传输错误: {}", session.getId(), exception);
    }
    
    /**
     * 静态方法：从外部触发状态更新
     */
    public static void notifyOrderStatusChange(Long orderId, String status, Map<String, Object> extraData) {
        WebSocketSession passengerSession = orderPassengerMap.get(orderId);
        WebSocketSession driverSession = orderDriverMap.get(orderId);
        
        Map<String, Object> message = new ConcurrentHashMap<>();
        message.put("type", "status_update");
        message.put("orderId", orderId);
        message.put("status", status);
        if (extraData != null) {
            message.putAll(extraData);
        }
        
        ObjectMapper mapper = new ObjectMapper();
        try {
            String json = mapper.writeValueAsString(message);
            TextMessage textMessage = new TextMessage(json);
            
            if (passengerSession != null && passengerSession.isOpen()) {
                passengerSession.sendMessage(textMessage);
            }
            if (driverSession != null && driverSession.isOpen()) {
                driverSession.sendMessage(textMessage);
            }
        } catch (IOException e) {
            logger.error("通知订单状态变更失败", e);
        }
    }
    
    /**
     * 静态方法：通知指定司机有派单（管理员派单时调用）
     */
    public static void notifyDriverDispatch(Long driverId, Map<String, Object> orderData) {
        String driverKey = "driver_" + driverId;
        WebSocketSession driverSession = driverSessions.get(driverKey);
        
        if (driverSession != null && driverSession.isOpen()) {
            Map<String, Object> message = new ConcurrentHashMap<>(orderData);
            message.put("type", "order_dispatched");
            
            ObjectMapper mapper = new ObjectMapper();
            try {
                String json = mapper.writeValueAsString(message);
                driverSession.sendMessage(new TextMessage(json));
                logger.info("已通知司机 {} 接收派单: {}", driverId, orderData.get("orderId"));
            } catch (IOException e) {
                logger.error("通知司机派单失败", e);
            }
        } else {
            logger.warn("司机 {} 不在线，无法通知派单", driverId);
        }
    }
    
    /**
     * 静态方法：通知乘客订单已被接受
     */
    public static void notifyPassengerOrderAccepted(Long orderId, Map<String, Object> driverInfo) {
        WebSocketSession passengerSession = orderPassengerMap.get(orderId);
        
        if (passengerSession != null && passengerSession.isOpen()) {
            Map<String, Object> message = new ConcurrentHashMap<>(driverInfo);
            message.put("type", "order_accepted");
            message.put("orderId", orderId);
            message.put("status", "ACCEPTED");
            
            ObjectMapper mapper = new ObjectMapper();
            try {
                String json = mapper.writeValueAsString(message);
                passengerSession.sendMessage(new TextMessage(json));
                logger.info("已通知乘客订单 {} 已被接受", orderId);
            } catch (IOException e) {
                logger.error("通知乘客订单接受失败", e);
            }
        }
    }
}
