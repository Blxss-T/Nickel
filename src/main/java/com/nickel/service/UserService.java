package com.nickel.service;

import com.nickel.entity.User;
import com.nickel.util.HibernateUtil;
import com.nickel.util.InputSanitizer;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public final class UserService {

    private UserService() {
    }

    public static User register(String name, String email, String password) {
        String cleanName = InputSanitizer.cleanText(name, 100);
        Optional<String> cleanEmail = InputSanitizer.cleanEmail(email);
        if (cleanEmail.isEmpty() || password == null || password.length() < 6) {
            return null;
        }

        return HibernateUtil.execute(session -> {
            User existing = session.createQuery("FROM User u WHERE u.email = :email", User.class)
                    .setParameter("email", cleanEmail.get())
                    .uniqueResult();
            if (existing != null) return null;

            User user = new User();
            user.setName(cleanName);
            user.setEmail(cleanEmail.get());
            user.setPasswordHash(org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt()));
            user.setRole("USER");
            session.persist(user);
            return user;
        });
    }

    public static User authenticate(String email, String password) {
        Optional<String> cleanEmail = InputSanitizer.cleanEmail(email);
        if (cleanEmail.isEmpty() || password == null) return null;

        User user = HibernateUtil.execute(session ->
                session.createQuery("FROM User u WHERE u.email = :email AND u.active = true", User.class)
                        .setParameter("email", cleanEmail.get())
                        .uniqueResult()
        );
        if (user == null) return null;
        if (!org.mindrot.jbcrypt.BCrypt.checkpw(password, user.getPasswordHash())) return null;
        return user;
    }

    public static User findById(Long id) {
        if (id == null) return null;
        return HibernateUtil.execute(session -> session.get(User.class, id));
    }

    public static User findByEmail(String email) {
        Optional<String> cleanEmail = InputSanitizer.cleanEmail(email);
        if (cleanEmail.isEmpty()) return null;
        return HibernateUtil.execute(session ->
                session.createQuery("FROM User u WHERE u.email = :email", User.class)
                        .setParameter("email", cleanEmail.get())
                        .uniqueResult()
        );
    }

    public static List<User> listAll() {
        return HibernateUtil.execute(session ->
                session.createQuery("FROM User u ORDER BY u.createdAt DESC", User.class).list()
        );
    }

    public static void updateRole(Long userId, String role) {
        if (userId == null || role == null) return;
        String cleanRole = "ADMIN".equals(role) ? "ADMIN" : "USER";
        HibernateUtil.execute(session -> {
            User u = session.get(User.class, userId);
            if (u != null) {
                u.setRole(cleanRole);
                session.merge(u);
            }
        });
    }

    public static void deactivate(Long userId) {
        if (userId == null) return;
        HibernateUtil.execute(session -> {
            User u = session.get(User.class, userId);
            if (u != null) {
                u.setActive(false);
                session.merge(u);
            }
        });
    }
}
