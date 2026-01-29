package com.blog.blog.repository;

import com.blog.blog.model.Post;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PostJdbcRepository {

    private final JdbcTemplate jdbc;

    public PostJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Post> findTitlesForUser(Integer authorId) {
        // Prepared statement przez "?" param
        String sql = "SELECT id, title, content, created_at, author_id FROM posts WHERE author_id = ?";
        return jdbc.query(sql, (rs, rowNum) -> {
            Post p = new Post();
            p.setId(rs.getInt("id"));
            p.setTitle(rs.getString("title"));
            p.setContent(rs.getString("content"));
            return p;
        }, authorId);
    }
}
