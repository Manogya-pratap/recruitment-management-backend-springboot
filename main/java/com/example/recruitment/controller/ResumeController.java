package com.example.recruitment.controller;

import com.example.recruitment.model.Profile;
import com.example.recruitment.model.User;
import com.example.recruitment.repository.ProfileRepository;
import com.example.recruitment.repository.UserRepository;
import com.example.recruitment.security.JwtUtil;
import com.example.recruitment.service.FileStorageService;
import com.example.recruitment.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class ResumeController {

    @Autowired private JwtUtil jwtUtil;
    @Autowired private UserRepository userRepository;
    @Autowired private ProfileRepository profileRepository;
    @Autowired private FileStorageService fileStorageService;
    @Autowired private ResumeService resumeService;

    @PostMapping("/uploadResume")
    public ResponseEntity<?> uploadResume(
            @RequestHeader("Authorization") String token,
            @RequestParam("file") MultipartFile file) {

        String email = jwtUtil.extractUsername(token.substring(7));
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) return ResponseEntity.badRequest().body("Invalid user");

        User user = userOpt.get();
        if (!"Applicant".equalsIgnoreCase(user.getUserType()))
            return ResponseEntity.status(403).body("Access denied");

        String path = fileStorageService.saveFile(file);
        Profile profile = resumeService.extractAndSaveResume(path, user);
        return ResponseEntity.ok(profile);
    }
}
