package com.group12.socialmedia.controller;

import com.group12.socialmedia.dto.PostDto;
import com.group12.socialmedia.model.User;
import com.group12.socialmedia.service.PostService;
import com.group12.socialmedia.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
public class HomeController {
    private final UserService userService;
    private final PostService postService;

    public HomeController(UserService userService, PostService postService) {
        this.userService = userService;
        this.postService = postService;
    }

    @GetMapping({"/","/home"})
    public String viewHome(Model model, HttpSession session){
        String email = (String) session.getAttribute("userEmail");
        if (email != null) {
            User user = userService.GetUserByEmail(email);
            model.addAttribute("user", user);
        } else {
            return "redirect:/login";
        }
        List<PostDto> postDtos = postService.getPosts();
        model.addAttribute("posts", postDtos);

        return "home";
    }

    @GetMapping("/profile")
    public String viewProfile(Model model, HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        if (email != null) {
            User user = userService.GetUserByEmail(email);
            model.addAttribute("user", user);
            return "profile";
        } else {
            return "redirect:/login";
        }
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            @RequestParam("fname") String fname,
            @RequestParam("lname") String lname,
            @RequestParam("bio") String bio,
            @RequestParam(value = "profilePic", required = false) MultipartFile profilePic,
            @RequestParam(value = "coverPic", required = false) MultipartFile coverPic,
            HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        if (email != null) {
            userService.updateUser(email, fname, lname, bio, profilePic, coverPic);
            return "redirect:/profile";
        } else {
            return "redirect:/login";
        }
    }
}