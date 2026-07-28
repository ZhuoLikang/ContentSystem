package com.zhuolikang.exercise.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhuolikang.exercise.dto.WebSocketMessage;
import com.zhuolikang.exercise.entity.Message;
import com.zhuolikang.exercise.service.MessageService;
import com.zhuolikang.exercise.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint("/ws/chat/{token}/{roomId}")
public class WebSocketServer {
    private static MessageService messageService;
    private static JwtUtil jwtUtil;

    @Autowired
    public void setMessageService(MessageService messageService) {
        WebSocketServer.messageService = messageService;
    }

    @Autowired
    public void setJwtUtil(JwtUtil jwtUtil) {
        WebSocketServer.jwtUtil = jwtUtil;
    }
    // 房间ID -> 用户ID -> Session
    private static final Map<Long, Map<Long, Session>> roomSessions = new ConcurrentHashMap<>();

    // 存储用户信息
    private Long userId;
    private Long roomId;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @OnOpen
    public void onOpen(Session session,
                       @PathParam("token") String token,
                       @PathParam("roomId") String roomIdStr) {
        try {
            // 验证token
            Map<String, Object> claims = jwtUtil.getClaimsFromToken(token);
            this.userId = ((Number) claims.get("userId")).longValue();
            this.roomId = Long.parseLong(roomIdStr);

            // 添加到房间
            roomSessions.computeIfAbsent(this.roomId, k -> new ConcurrentHashMap<>())
                    .put(this.userId, session);

            // 发送加入通知
            sendJoinNotice();

            System.out.println("用户 " + userId + " 加入了房间 " + roomId);
        } catch (Exception e) {
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "Token验证失败"));
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    @OnClose
    public void onClose(Session session) {
        if (userId != null && roomId != null) {
            Map<Long, Session> room = roomSessions.get(roomId);
            if (room != null) {
                room.remove(userId);
                if (room.isEmpty()) {
                    roomSessions.remove(roomId);
                }
            }

            // 发送离开通知
            sendLeaveNotice();

            System.out.println("用户 " + userId + " 离开了房间 " + roomId);
        }
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            WebSocketMessage wsMessage = objectMapper.readValue(message, WebSocketMessage.class);

            // 处理不同类型的消息
            switch (wsMessage.getType()) {
                case "MESSAGE":
                    handleChatMessage(wsMessage);
                    break;
                case "JOIN":
                    handleJoinMessage(wsMessage);
                    break;
                case "LEAVE":
                    handleLeaveMessage(wsMessage);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
    }
    private void handleChatMessage(WebSocketMessage wsMessage) {
        // 保存到数据库
        Message message = new Message();
        message.setRoomId(roomId);
        message.setSenderId(userId);
        message.setContent(wsMessage.getContent());

        try {
            messageService.saveMessage(message);

            // 广播消息给房间内所有用户
            broadcastToRoom(wsMessage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleJoinMessage(WebSocketMessage wsMessage) {
        // 处理加入消息
        broadcastToRoom(wsMessage);
    }

    private void handleLeaveMessage(WebSocketMessage wsMessage) {
        // 处理离开消息
        broadcastToRoom(wsMessage);
    }

    private void sendJoinNotice() {
        WebSocketMessage notice = new WebSocketMessage();
        notice.setType("NOTICE");
        notice.setRoomId(roomId);
        notice.setSenderId(userId);
        notice.setContent("用户加入了聊天室");
        notice.setTimestamp(System.currentTimeMillis());

        broadcastToRoom(notice);
    }

    private void sendLeaveNotice() {
        WebSocketMessage notice = new WebSocketMessage();
        notice.setType("NOTICE");
        notice.setRoomId(roomId);
        notice.setSenderId(userId);
        notice.setContent("用户离开了聊天室");
        notice.setTimestamp(System.currentTimeMillis());

        broadcastToRoom(notice);
    }

    private void broadcastToRoom(WebSocketMessage message) {
        Map<Long, Session> room = roomSessions.get(roomId);
        if (room != null) {
            String jsonMessage;
            try {
                jsonMessage = objectMapper.writeValueAsString(message);

                for (Session session : room.values()) {
                    if (session.isOpen()) {
                        session.getAsyncRemote().sendText(jsonMessage);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void sendMessageToUser(Long roomId, Long userId, WebSocketMessage message) {
        Map<Long, Session> room = roomSessions.get(roomId);
        if (room != null) {
            Session session = room.get(userId);
            if (session != null && session.isOpen()) {
                try {
                    String jsonMessage = objectMapper.writeValueAsString(message);
                    session.getAsyncRemote().sendText(jsonMessage);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

}
