package com.Pratyush.BlogAPIapp.DTO;

import java.time.LocalDateTime;

public class CommentResponse {

    private int id;
    private String username;
    private int postId;
    private String comment;
    private LocalDateTime createdAt;

    public CommentResponse() {
    }

    public CommentResponse(int id, String username, int postId, String comment, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.postId = postId;
        this.comment = comment;
        this.createdAt=createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String content) {
        this.comment = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
