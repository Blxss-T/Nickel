package com.nickel.util;

import com.nickel.entity.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;
import org.hibernate.service.ServiceRegistry;

import java.util.function.Consumer;
import java.util.function.Function;

public final class HibernateUtil {

    private static volatile SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            synchronized (HibernateUtil.class) {
                if (sessionFactory == null) {
                    sessionFactory = buildSessionFactory();
                }
            }
        }
        return sessionFactory;
    }

    private static SessionFactory buildSessionFactory() {
        String dbUrl = getEnv("DB_URL", "jdbc:postgresql://localhost:5432/nickel");
        String dbUser = getEnv("DB_USER", "postgres");
        String dbPassword = getEnv("DB_PASSWORD", "postgres");

        Configuration config = new Configuration();
        config.setProperty(Environment.DRIVER, "org.postgresql.Driver");
        config.setProperty(Environment.URL, dbUrl);
        config.setProperty(Environment.USER, dbUser);
        config.setProperty(Environment.PASS, dbPassword);
        config.setProperty(Environment.DIALECT, "org.hibernate.dialect.PostgreSQLDialect");
        config.setProperty(Environment.HBM2DDL_AUTO, "update");
        config.setProperty(Environment.SHOW_SQL, "false");

        config.addAnnotatedClass(User.class);
        config.addAnnotatedClass(com.nickel.entity.Post.class);
        config.addAnnotatedClass(com.nickel.entity.ChatHistory.class);

        ServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySettings(config.getProperties())
                .build();

        SessionFactory sf = config.buildSessionFactory(registry);
        seedDefaultAdminIfConfigured(sf);
        return sf;
    }

    private static String getEnv(String key, String defaultValue) {
        String value = System.getenv(key);
        return value != null && !value.isBlank() ? value.trim() : defaultValue;
    }

    private static void seedDefaultAdminIfConfigured(SessionFactory sf) {
        String email = System.getenv("DEFAULT_ADMIN_EMAIL");
        String password = System.getenv("DEFAULT_ADMIN_PASSWORD");
        String name = System.getenv("DEFAULT_ADMIN_NAME");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return;
        }

        try (Session session = sf.openSession()) {
            session.beginTransaction();
            try {
                User existing = session.createQuery("FROM User u WHERE u.email = :email", User.class)
                        .setParameter("email", email.trim())
                        .uniqueResult();
                if (existing != null) {
                    session.getTransaction().commit();
                    return;
                }
                User admin = new User();
                admin.setName(name != null && !name.isBlank() ? name.trim() : "Admin");
                admin.setEmail(email.trim());
                admin.setPasswordHash(org.mindrot.jbcrypt.BCrypt.hashpw(password.trim(), org.mindrot.jbcrypt.BCrypt.gensalt()));
                admin.setRole("ADMIN");
                session.persist(admin);
                session.getTransaction().commit();
            } catch (Exception e) {
                session.getTransaction().rollback();
                throw e;
            }
        }
    }

    public static <T> T execute(Function<Session, T> action) {
        try (Session session = getSessionFactory().openSession()) {
            session.beginTransaction();
            try {
                T result = action.apply(session);
                session.getTransaction().commit();
                return result;
            } catch (Exception e) {
                session.getTransaction().rollback();
                throw e;
            }
        }
    }

    public static void execute(Consumer<Session> action) {
        execute(session -> {
            action.accept(session);
            return null;
        });
    }

    public static void closeSessionFactory() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}
