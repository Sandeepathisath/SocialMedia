package com.group12.socialmedia.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PostDto {
    private Long id;
    private String content;
    private String createdAt;
    private int likeCount;
    private String authorName;
    private String authorHeadline;
    private List<CommentDto> comments;
    private String authorProfilePic;
    private String imagePath;
    private PostDto originalPost;
    private String authorEmail;

    public PostDto() {
    }

    public PostDto(Long id, String content, String createdAt, int likeCount,
                   String authorName, String authorHeadline,
                   List<CommentDto> comments, String authorProfilePic, String imagePath, PostDto originalPost, String authorEmail) {
        this.id = id;
        this.content = content;
        this.createdAt = createdAt;
        this.likeCount = likeCount;
        this.authorName = authorName;
        this.authorHeadline = authorHeadline;
        this.comments = comments;
        this.authorProfilePic = authorProfilePic;
        this.imagePath = imagePath;
        this.originalPost = originalPost;
        this.authorEmail = authorEmail;
    }
}