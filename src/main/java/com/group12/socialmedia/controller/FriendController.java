package com.group12.socialmedia.controller;

import com.group12.socialmedia.model.FriendRequest;
import com.group12.socialmedia.model.RequestStatus;
import com.group12.socialmedia.model.User;
import com.group12.socialmedia.repository.UserRepository;
import com.group12.socialmedia.repository.FriendRequestRepository;
import com.group12.socialmedia.service.FriendService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/network")
public class FriendController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private FriendRequestRepository friendRequestRepo;

    @Autowired
    private FriendService friendService;

    // -------------------------
    // LOAD PAGE
    // -------------------------
    @GetMapping
    public String networkPage(Model model, HttpSession session) {

        String email = (String) session.getAttribute("userEmail");

        if (email == null) return "redirect:/login";

        User currentUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Find all requests where the currentUser is sender or receiver
        List<FriendRequest> allRequests = friendRequestRepo.findBySenderOrReceiver(currentUser, currentUser);

        // Collect IDs of users that are already connected or have pending/declined requests
        Set<Long> connectedUserIds = allRequests.stream()
                .map(req -> req.getSender().getId().equals(currentUser.getId()) ? req.getReceiver().getId() : req.getSender().getId())
                .collect(Collectors.toSet());
        connectedUserIds.add(currentUser.getId());

        // Filtered users list (suggestions)
        List<User> users = userRepo.findAll()
                .stream()
                .filter(u -> !connectedUserIds.contains(u.getId()))
                .toList();

        model.addAttribute("users", users);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("user", currentUser); // Required by the sidebar (navbar&sidebar :: left-sidebar)

        // 🔥 THIS IS WHAT YOU WERE MISSING
        List<FriendRequest> pendingRequests =
                friendService.getPendingRequests(currentUser);

        model.addAttribute("pendingRequests", pendingRequests);

        return "network";
    }

    // -------------------------
    // SEND REQUEST
    // -------------------------
    @PostMapping("/request/{id}")
    public String sendRequest(@PathVariable Long id, HttpSession session) {

        String email = (String) session.getAttribute("userEmail");
        if (email == null) return "redirect:/login";

        User sender = userRepo.findByEmail(email).orElseThrow();
        User receiver = userRepo.findById(id).orElseThrow();

        friendService.sendRequest(sender, receiver);

        return "redirect:/network";
    }

    // -------------------------
    // ACCEPT
    // -------------------------
    @PostMapping("/accept/{id}")
    public String accept(@PathVariable Long id) {
        friendService.acceptRequest(id);
        return "redirect:/network";
    }

    // -------------------------
    // DECLINE
    // -------------------------
    @PostMapping("/decline/{id}")
    public String decline(@PathVariable Long id) {
        friendService.declineRequest(id);
        return "redirect:/network";
    }
}