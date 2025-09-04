package com.Pratyush.BlogAPIapp.Controller;


import com.Pratyush.BlogAPIapp.DTO.PostDTO;
import com.Pratyush.BlogAPIapp.DTO.PostResponse;
import com.Pratyush.BlogAPIapp.Service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("posts")
public class PostController {

    PostService service;

    public PostController(PostService service) {
        this.service = service;
    }

    @Operation(
            summary = "Create a new blog post",
            description = "Creates a new blog post for a given user. The request body must contain the post title, content, and the author's username."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Post created successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PostResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Not Authorized user"),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            )
    })
    @PostMapping("/")
    public ResponseEntity<?> postBlog(@RequestBody PostDTO postDTO)
    {

            return service.postBlog(postDTO);
    }


    @Operation(
            summary = "Fetch all blog posts",
            description = "Returns a list of all blog posts with title, content, author username, and created timestamp."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved list of blogs",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PostResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Authentication required"),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            )
    })
    @GetMapping("/")
    public ResponseEntity<?> getAllBlogs()
    {
        return service.getAllBlogs();
    }


    @Operation(
            summary = "Get a blog post by ID",
            description = "Fetches a blog post using its unique ID. If the post exists, it returns a PostResponse DTO containing title, content, author's username, and creation date."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "202",
                    description = "Post found successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PostResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or Post not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Authentication required")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getPostById(@PathVariable int id)
    {
        return service.getPostById(id);
    }


    @Operation(
            summary = "Update a blog post",
            description = "Updates the title and content of a blog post. Only the author of the post can perform this operation."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "202",
                    description = "Post updated successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PostResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Post not found or invalid request",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User is not the author of the post",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePostById(@PathVariable int id, @RequestBody PostDTO postDTO)
    {
        return service.updatePostById(id, postDTO);
    }


    @Operation(
            summary = "Delete a blog post by ID",
            description = "Deletes a blog post using its unique ID. Only the author of the post can delete it."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Post deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or post not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "You are not the author of this post",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePostById(@PathVariable int id)
    {
        return service.deletePostById(id);
    }


    @Operation(
            summary = "Fetch all blog posts of a user",
            description = "Returns a list of all blog posts created by a specific user, identified by their username. Each post contains id, title, content, author's username, and last updated timestamp."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved list of user's posts",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PostResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Authentication required"),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            )
    })
    @GetMapping("/user/{username}")
    public ResponseEntity<?> getPostsByUsername(@PathVariable String username)
    {
        return service.getPostsByUsername(username);
    }
}
