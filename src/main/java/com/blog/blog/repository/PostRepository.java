package com.blog.blog.repository;

import com.blog.blog.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Integer> {

    List<Post> findAllByAuthor_Username(String username);

    boolean existsByIdAndAuthor_Username(Integer id, String username);
}
