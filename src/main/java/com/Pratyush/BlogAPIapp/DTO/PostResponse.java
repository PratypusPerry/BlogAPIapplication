package com.Pratyush.BlogAPIapp.DTO;

import java.time.LocalDateTime;

public class PostResponse {

    private int id;
    private String title;
    private String content;
    private String username;
    private LocalDateTime definedAt;

    public PostResponse() {
    }

    public PostResponse(int id,String title, String content, String username, LocalDateTime definedAt) {
        this.id=id;
        this.title = title;
        this.content = content;
        this.username = username;
        this.definedAt = definedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public LocalDateTime getDefinedAt() {
        return definedAt;
    }

    public void setDefinedAt(LocalDateTime definedAt) {
        this.definedAt = definedAt;
    }
}
