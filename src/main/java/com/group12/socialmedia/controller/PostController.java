package com.group12.socialmedia.controller;

import com.group12.socialmedia.model.Comment;
import com.group12.socialmedia.model.Post;
import com.group12.socialmedia.model.User;
import com.group12.socialmedia.repository.CommentRepository;
import com.group12.socialmedia.repository.PostRepository;

import com.group12.socialmedia.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/posts")
public class PostController {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public PostController(PostRepository postRepository, CommentRepository commentRepository, UserRepository userReository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userReository;
    }

    @PostMapping("/create")
    public String createPost(@RequestParam("content") String content,
                             @RequestParam(value = "postImage", required = false) MultipartFile postImage,
                             HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return "redirect:/login";
        }
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            Post post = new Post();
            post.setContent(content);
            post.setUser(user);
            post.setCreatedAt(new Date());

            String imagePath = saveImage(postImage, "post");
            if (imagePath != null) {
                post.setImagePath(imagePath);
            }

            postRepository.save(post);

            // Increment post count
            user.setPostCount(user.getPostCount() + 1);
            userRepository.save(user);
        }

        return "redirect:/home";
    }

    private String saveImage(MultipartFile file, String prefix) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = prefix + "_" + UUID.randomUUID().toString() + extension;

            // Define directories
            Path srcUploadDir = Paths.get("src/main/resources/static/uploads");
            Path targetUploadDir = Paths.get("target/classes/static/uploads");

            // Ensure directories exist
            Files.createDirectories(srcUploadDir);
            Files.createDirectories(targetUploadDir);

            // Paths to write
            Path srcFilePath = srcUploadDir.resolve(fileName);
            Path targetFilePath = targetUploadDir.resolve(fileName);

            // Copy file to src
            Files.copy(file.getInputStream(), srcFilePath, StandardCopyOption.REPLACE_EXISTING);

            // Copy file to target (compilation output)
            Files.copy(file.getInputStream(), targetFilePath, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/" + fileName;
        } catch (IOException e) {
            throw new RuntimeException("Could not store file", e);
        }
    }

    @PostMapping("/{id}/like")
    @ResponseBody
    public int likePost(@PathVariable("id") Long id, HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) return 0;

        Optional<Post> postOpt = postRepository.findById(id);
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (postOpt.isPresent() && userOpt.isPresent()) {
            Post post = postOpt.get();
            User user = userOpt.get();
            
            if (post.getLikedByUsers().contains(user)) {
                post.getLikedByUsers().remove(user);
                post.setLikeCount(post.getLikeCount() - 1);
            } else {
                post.getLikedByUsers().add(user);
                post.setLikeCount(post.getLikeCount() + 1);
            }
            postRepository.save(post);
            return post.getLikeCount();
        }
        return 0;
    }

    @PostMapping("/{id}/comment")
    public String addComment(@PathVariable("id") Long id, @RequestParam("commentText") String commentText, HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return "redirect:/login";
        }

        Optional<Post> postOpt = postRepository.findById(id);
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (postOpt.isPresent() && userOpt.isPresent()) {
            Post post = postOpt.get();
            User user = userOpt.get();

            Comment comment = new Comment();
            comment.setText(commentText);
            comment.setPost(post);
            comment.setUser(user);
            comment.setCreatedAt(new Date());
            commentRepository.save(comment);
        }

        return "redirect:/home";
    }

    @PostMapping("/{id}/reshare")
    public String resharePost(@PathVariable("id") Long id, HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return "redirect:/login";
        }

        Optional<Post> postOpt = postRepository.findById(id);
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (postOpt.isPresent() && userOpt.isPresent()) {
            Post originalPost = postOpt.get();
            User user = userOpt.get();

            Post reshare = new Post();
            reshare.setContent(""); 
            if (originalPost.getOriginalPost() != null) {
                reshare.setOriginalPost(originalPost.getOriginalPost());
            } else {
                reshare.setOriginalPost(originalPost);
            }
            reshare.setUser(user);
            reshare.setCreatedAt(new Date());
            postRepository.save(reshare);

            // Increment post count
            user.setPostCount(user.getPostCount() + 1);
            userRepository.save(user);
        }

        return "redirect:/home";
    }

    @PostMapping("/{id}/delete")
    public String deletePost(@PathVariable("id") Long id, HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return "redirect:/login";
        }

        Optional<Post> postOpt = postRepository.findById(id);
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (postOpt.isPresent() && userOpt.isPresent()) {
            Post post = postOpt.get();
            User user = userOpt.get();

            if (post.getUser().getEmail().equals(email)) {
                java.util.List<Post> reshares = postRepository.findByOriginalPost(post);
                for (Post reshare : reshares) {
                    reshare.setOriginalPost(null);
                    postRepository.save(reshare);
                }

                postRepository.delete(post);

                if (user.getPostCount() > 0) {
                    user.setPostCount(user.getPostCount() - 1);
                    userRepository.save(user);
                }
            }
        }

        return "redirect:/home";
    }
}
