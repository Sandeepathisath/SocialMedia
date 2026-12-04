package com.group12.socialmedia.service;

import com.group12.socialmedia.model.User;
import com.group12.socialmedia.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User GetUserByEmail(String email){
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));
    }

    public User updateUser(String email, String fname, String lname, String bio, MultipartFile profilePic, MultipartFile coverPic) {
        User user = GetUserByEmail(email);
        user.setFname(fname);
        user.setLname(lname);
        user.setBio(bio);

        String profilePicPath = saveImage(profilePic, "avatar");
        if (profilePicPath != null) {
            user.setProfilePicPath(profilePicPath);
        }

        String coverPicPath = saveImage(coverPic, "cover");
        if (coverPicPath != null) {
            user.setCoverPicPath(coverPicPath);
        }

        return userRepository.save(user);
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
}