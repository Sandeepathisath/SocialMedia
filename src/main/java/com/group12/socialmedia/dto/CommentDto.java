package com.group12.socialmedia.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentDto {
    private Long id;
    private String text;
    private String authorName;
    private String timeAgo;
    private String authorProfilePic;

    public CommentDto() {
    }

    public CommentDto(Long id, String text, String authorName, String timeAgo, String authorProfilePic) {
        this.id = id;
        this.text = text;
        this.authorName = authorName;
        this.timeAgo = timeAgo;
        this.authorProfilePic = authorProfilePic;
    }
}