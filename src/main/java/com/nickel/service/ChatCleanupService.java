package com.nickel.service;

import com.nickel.util.HibernateUtil;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public final class ChatCleanupService {

    private ChatCleanupService() {
    }

    public static int deleteOlderThan(int days) {
        Instant cutoff = Instant.now().minus(days, ChronoUnit.DAYS);
        return HibernateUtil.execute(session ->
                session.createMutationQuery("DELETE FROM ChatHistory ch WHERE ch.timestamp < :cutoff")
                        .setParameter("cutoff", cutoff)
                        .executeUpdate()
        );
    }
}
