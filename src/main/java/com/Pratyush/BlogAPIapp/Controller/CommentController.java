package com.Pratyush.BlogAPIapp.Controller;

import com.Pratyush.BlogAPIapp.DTO.CommentDTO;
import com.Pratyush.BlogAPIapp.DTO.CommentResponse;
import com.Pratyush.BlogAPIapp.DTO.UpdatedCommentDTO;
import com.Pratyush.BlogAPIapp.Service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("comments")
public class CommentController {

    CommentService service;

    public CommentController(CommentService service) {
        this.service = service;
    }

    @Operation(
            summary = "Post a new comment",
            description = "Creates a new comment on a post. The logged-in user is automatically set as the author."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Comment created successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CommentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid postId or request data",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "403", description = "Unauthorized user")
    })
    @PostMapping("/")
    public ResponseEntity<?> postComment(@RequestBody CommentDTO commentDTO)
    {
        return service.postComment(commentDTO);
    }


    @Operation(
            summary = "Get comments of a post",
            description = "Fetches all comments for a given post by its ID. Requires authorization."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Comments fetched successfully",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = CommentResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid post ID or post not found",
                    content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "403", description = "Unauthorized user")
    })
    @GetMapping("")
    public ResponseEntity<?> getComments(@RequestParam("postId") int postId)
    {
        return service.getComments(postId);
    }


    @Operation(
            summary = "Get a comment by ID",
            description = "Retrieves a comment by its ID. Requires authorization."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Comment retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CommentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No such comment found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = String.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Unauthorized access",
                    content = @Content(mediaType = "application/json")
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getCommentById(@PathVariable int id)
    {
        return service.getCommentById(id);
    }


    @Operation(
            summary = "Update an existing comment",
            description = "Allows the logged-in user to update their own comment by providing the comment ID and new content."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Comment updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CommentResponse.class))),
            @ApiResponse(responseCode = "403", description = "User is not the owner of the comment"),
            @ApiResponse(responseCode = "404", description = "User not present or comment not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateComment(@PathVariable int id, @RequestBody UpdatedCommentDTO updatedCommentDTO)
    {
        return service.updateComment(id,updatedCommentDTO);
    }


    @Operation(
            summary = "Delete a comment",
            description = "Deletes a comment by ID. Only the comment author or the post author can delete it."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Comment deleted successfully",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "User is not authorized to delete this comment",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Comment, Post, or User not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = String.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable int id)
    {
        return service.deleteComment(id);
    }
}
