package com.Pratyush.BlogAPIapp.DTO;

public class UpdatedCommentDTO {

    private String updatedComment;

    public UpdatedCommentDTO() {
    }

    public UpdatedCommentDTO(String updatedComment) {
        this.updatedComment = updatedComment;
    }

    public String getUpdatedComment() {
        return updatedComment;
    }

    public void setUpdatedComment(String updatedComment) {
        this.updatedComment = updatedComment;
    }
}
