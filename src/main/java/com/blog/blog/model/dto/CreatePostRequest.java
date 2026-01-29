package com.blog.blog.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreatePostRequest {
    @NotBlank
    @Size(max = 200)
    public String title;

    @NotBlank
    @Size(max = 10_000)
    public String content;
}