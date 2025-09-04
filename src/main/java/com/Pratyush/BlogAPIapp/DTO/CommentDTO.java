package com.Pratyush.BlogAPIapp.DTO;


public class CommentDTO {

    private int postId;
    private String comment;

    public CommentDTO() {
    }

    public CommentDTO(int postId, String comment) {
        this.postId = postId;
        this.comment = comment;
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

    public void setComment(String comment) {
        this.comment = comment;
    }
}
