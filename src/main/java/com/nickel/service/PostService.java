package com.nickel.service;

import com.nickel.entity.Post;
import com.nickel.util.HibernateUtil;
import com.nickel.util.InputSanitizer;

import java.util.List;

public final class PostService {

    private PostService() {
    }

    public static Post createPost(Long authorId, String title, String content, String mood) {
        if (authorId == null) return null;
        String cleanTitle = InputSanitizer.cleanText(title, 200);
        String cleanContent = InputSanitizer.cleanMultilineText(content, 10000);
        String cleanMood = InputSanitizer.cleanText(mood, 50);
        if (cleanTitle.isBlank() || cleanContent.isBlank()) return null;

        return HibernateUtil.execute(session -> {
            Post post = new Post();
            post.setAuthorId(authorId);
            post.setTitle(cleanTitle);
            post.setContent(cleanContent);
            post.setMood(cleanMood);
            session.persist(post);
            return post;
        });
    }

    public static List<Post> listRecent(int limit) {
        return HibernateUtil.execute(session ->
                session.createQuery("FROM Post p ORDER BY p.createdAt DESC", Post.class)
                        .setMaxResults(Math.max(1, Math.min(limit, 100)))
                        .list()
        );
    }

    public static List<Post> listByUser(Long userId) {
        if (userId == null) return List.of();
        return HibernateUtil.execute(session ->
                session.createQuery("FROM Post p WHERE p.authorId = :uid ORDER BY p.createdAt DESC", Post.class)
                        .setParameter("uid", userId)
                        .list()
        );
    }

    public static Post findById(Long id) {
        if (id == null) return null;
        return HibernateUtil.execute(session -> session.get(Post.class, id));
    }

    public static void encourage(Long postId) {
        if (postId == null) return;
        HibernateUtil.execute(session -> {
            Post p = session.get(Post.class, postId);
            if (p != null) {
                p.setEncouragementCount(p.getEncouragementCount() + 1);
                session.merge(p);
            }
        });
    }

    public static void flagPost(Long postId) {
        if (postId == null) return;
        HibernateUtil.execute(session -> {
            Post p = session.get(Post.class, postId);
            if (p != null) {
                p.setFlagged(true);
                session.merge(p);
            }
        });
    }

    public static void deletePost(Long postId) {
        if (postId == null) return;
        HibernateUtil.execute(session -> {
            Post p = session.get(Post.class, postId);
            if (p != null) session.remove(p);
        });
    }
}
