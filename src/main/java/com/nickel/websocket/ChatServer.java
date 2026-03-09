package com.nickel.websocket;

import com.nickel.service.ChatHistoryService;
import com.nickel.util.InputSanitizer;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/chat/{username}")
public class ChatServer {

    private static final Map<String, Session> SESSIONS = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) {
        String clean = InputSanitizer.cleanText(username, 100);
        if (clean.isBlank()) clean = "Anonymous";
        SESSIONS.put(clean, session);
        broadcast(new ChatMessage("system", clean + " joined the chat", Instant.now()));
    }

    @OnMessage
    public void onMessage(String message, @PathParam("username") String username) {
        String cleanUser = InputSanitizer.cleanText(username, 100);
        if (cleanUser.isBlank()) cleanUser = "Anonymous";
        String cleanMsg = InputSanitizer.cleanMultilineText(message, 2000);
        if (cleanMsg.isBlank()) return;

        ChatHistoryService.save(cleanUser, cleanMsg);
        broadcast(new ChatMessage(cleanUser, cleanMsg, Instant.now()));
    }

    @OnClose
    public void onClose(Session session, @PathParam("username") String username) {
        String clean = InputSanitizer.cleanText(username, 100);
        SESSIONS.entrySet().removeIf(e -> e.getValue().equals(session));
        broadcast(new ChatMessage("system", clean + " left the chat", Instant.now()));
    }

    @OnError
    public void onError(Throwable t) {
        t.printStackTrace();
    }

    private void broadcast(ChatMessage msg) {
        String json = toJson(msg);
        SESSIONS.forEach((user, session) -> {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(json);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private String toJson(ChatMessage msg) {
        return String.format("{\"sender\":\"%s\",\"content\":\"%s\",\"timestamp\":\"%s\"}",
                escapeJson(msg.getSender()),
                escapeJson(msg.getContent()),
                msg.getTimestamp().toString());
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
