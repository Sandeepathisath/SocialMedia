package com.group12.socialmedia.controller;

import com.group12.socialmedia.model.User;
import com.group12.socialmedia.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class SearchController {
    private final UserRepository userRepository;

    public SearchController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/api/users/search")
    public List<Map<String, Object>> searchUsers(@RequestParam("query") String query) {
        List<Map<String, Object>> results = new ArrayList<>();
        if (query == null || query.trim().length() < 1) {
            return results;
        }

        String searchStr = query.trim();
        List<User> users = userRepository.findByFnameContainingIgnoreCaseOrLnameContainingIgnoreCase(searchStr, searchStr);

        for (User user : users) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("name", user.getFname() + " " + user.getLname());
            userMap.put("email", user.getEmail());
            userMap.put("profilePicPath", user.getProfilePicPath() != null ? user.getProfilePicPath() : "/images/default-avatar.png");
            results.add(userMap);
        }

        return results;
    }
}
