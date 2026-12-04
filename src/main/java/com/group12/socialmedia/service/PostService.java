package com.group12.socialmedia.service;

import com.group12.socialmedia.common.DateTime;
import com.group12.socialmedia.dto.CommentDto;
import com.group12.socialmedia.dto.PostDto;
import com.group12.socialmedia.model.Post;
import com.group12.socialmedia.repository.PostRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {
    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public List<PostDto> getPosts(){
        List<Post>posts = postRepository.findAllByOrderByCreatedAtDesc();

        return posts.stream().map(post->{
                List<CommentDto> commentDtos = post.getComments().stream().map(comment->
                        new CommentDto(
                                comment.getId(),
                                comment.getText(),
                                comment.getUser().getFname() +" " +comment.getUser().getLname(),
                                DateTime.getRelativeTime(comment.getCreatedAt()),
                                comment.getUser().getProfilePicPath())
                ).toList();
                PostDto originalPostDto = null;
                if (post.getOriginalPost() != null) {
                    Post orig = post.getOriginalPost();
                    originalPostDto = new PostDto(
                            orig.getId(),
                            orig.getContent(),
                            DateTime.getRelativeTime(orig.getCreatedAt()),
                            orig.getLikeCount(),
                            orig.getUser().getFname() + " " + orig.getUser().getLname(),
                            orig.getUser().getBio(),
                            new java.util.ArrayList<>(),
                            orig.getUser().getProfilePicPath(),
                            orig.getImagePath(),
                            null,
                            orig.getUser().getEmail()
                    );
                }
                return new PostDto(
                        post.getId(),
                        post.getContent(),
                        DateTime.getRelativeTime(post.getCreatedAt()),
                        post.getLikeCount(),
                        post.getUser().getFname() + " " + post.getUser().getLname(),
                        post.getUser().getBio(),
                        commentDtos,
                        post.getUser().getProfilePicPath(),
                        post.getImagePath(),
                        originalPostDto,
                        post.getUser().getEmail()
                );
        }).toList();
    }
}