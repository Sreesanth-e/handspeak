package com.handspeak.controller;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SignalingHandler extends TextWebSocketHandler {
    private final Map<String, Set<WebSocketSession>> rooms = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String meetingId = getMeetingId(session);
        if (meetingId == null) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }

        rooms.computeIfAbsent(meetingId, k -> ConcurrentHashMap.newKeySet()).add(session);
        System.out.println("WebSocket Connected: Session " + session.getId() + " joined meeting " + meetingId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String meetingId = getMeetingId(session);
        if (meetingId != null) {
            Set<WebSocketSession> room = rooms.get(meetingId);
            if (room != null) {
                room.remove(session);
                if (room.isEmpty()) {
                    rooms.remove(meetingId);
                }
            }
        }
        System.out.println("WebSocket Disconnected: Session " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String meetingId = getMeetingId(session);
        if (meetingId == null) return;

        Set<WebSocketSession> room = rooms.get(meetingId);
        if (room == null) return;

        for (WebSocketSession targetSession : room) {
            if (targetSession.isOpen() && !targetSession.getId().equals(session.getId())) {
                try {
                    targetSession.sendMessage(message);
                } catch (IOException e) {
                    System.err.println("Error sending message in meeting " + meetingId + ": " + e.getMessage());
                }
            }
        }
    }

    private String getMeetingId(WebSocketSession session) {
        String path = session.getUri().getPath();
        if (path == null) return null;
        String[] parts = path.split("/");
        for (int i = parts.length - 1; i >= 0; i--) {
            if (!parts[i].isEmpty() && !parts[i].equals("meeting") && !parts[i].equals("ws")) {
                return parts[i];
            }
        }
        return null;
    }
}
