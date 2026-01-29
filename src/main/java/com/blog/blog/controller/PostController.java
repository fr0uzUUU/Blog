package com.blog.blog.controller;

import com.blog.blog.model.Post;
import com.blog.blog.model.User;
import com.blog.blog.model.dto.CreatePostRequest;
import com.blog.blog.repository.PostJdbcRepository;
import com.blog.blog.repository.PostRepository;
import com.blog.blog.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostController {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostJdbcRepository postJdbcRepository;

    public PostController(
            PostRepository postRepository,
            UserRepository userRepository,
            PostJdbcRepository postJdbcRepository
    ) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.postJdbcRepository = postJdbcRepository;
    }

    @GetMapping
    public List<Post> getAll() {
        return postRepository.findAll();
    }
    @GetMapping("/mine")
    public List<Post> myPosts(@AuthenticationPrincipal UserDetails principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        return postRepository.findAllByAuthor_Username(principal.getUsername());
    }
    @GetMapping("/mine/sql")
    public List<Post> myPostsSql(@AuthenticationPrincipal UserDetails principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        User user = userRepository.findByUsername(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        return postJdbcRepository.findTitlesForUser(user.getId());
    }

    @GetMapping("/{id}")
    public Post getOne(@PathVariable Integer id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Post create(
            @Valid @RequestBody CreatePostRequest req,
            @AuthenticationPrincipal UserDetails principal
    ) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        User author = userRepository.findByUsername(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Post post = new Post();
        post.setId(null);
        post.setTitle(req.title);
        post.setContent(req.content);
        post.setAuthor(author);
        post.setCreatedAtNow();

        return postRepository.save(post);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails principal
    ) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        boolean exists = postRepository.existsByIdAndAuthor_Username(id, principal.getUsername());
        if (!exists) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Post not found (or not yours)"
            );
        }

        postRepository.deleteById(id);
    }
}
