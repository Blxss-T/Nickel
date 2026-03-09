package com.nickel.service;

import com.nickel.entity.ChatHistory;
import com.nickel.util.HibernateUtil;
import com.nickel.util.InputSanitizer;

import java.util.List;

public final class ChatHistoryService {

    private ChatHistoryService() {
    }

    public static void save(String senderUsername, String message) {
        String cleanSender = InputSanitizer.cleanText(senderUsername, 100);
        String cleanMessage = InputSanitizer.cleanMultilineText(message, 2000);
        if (cleanSender.isBlank() || cleanMessage.isBlank()) return;

        HibernateUtil.execute(session -> {
            ChatHistory ch = new ChatHistory();
            ch.setSenderUsername(cleanSender);
            ch.setMessage(cleanMessage);
            session.persist(ch);
        });
    }

    public static List<ChatHistory> getRecent(int limit) {
        return HibernateUtil.execute(session ->
                session.createQuery("FROM ChatHistory ch ORDER BY ch.timestamp DESC", ChatHistory.class)
                        .setMaxResults(Math.max(1, Math.min(limit, 500)))
                        .list()
        );
    }

    public static void deleteAll() {
        HibernateUtil.execute(session ->
                session.createMutationQuery("DELETE FROM ChatHistory").executeUpdate()
        );
    }
}
