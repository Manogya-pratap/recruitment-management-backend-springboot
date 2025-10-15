package com.example.recruitment.controller;

import com.example.recruitment.model.Job;
import com.example.recruitment.model.Profile;
import com.example.recruitment.model.User;
import com.example.recruitment.repository.JobRepository;
import com.example.recruitment.repository.ProfileRepository;
import com.example.recruitment.repository.UserRepository;
import com.example.recruitment.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired private JwtUtil jwtUtil;
    @Autowired private UserRepository userRepository;
    @Autowired private JobRepository jobRepository;
    @Autowired private ProfileRepository profileRepository;

    private boolean isAdmin(String token) {
        String email = jwtUtil.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElse(null); // ✅ Fixed line
        return user != null && "Admin".equalsIgnoreCase(user.getUserType());
    }

    @PostMapping("/job")
    public ResponseEntity<?> createJob(
            @RequestHeader("Authorization") String token,
            @RequestBody Job job) {

        if (!isAdmin(token)) return ResponseEntity.status(403).body("Access denied");

        String email = jwtUtil.extractUsername(token.substring(7));
        User admin = userRepository.findByEmail(email).orElse(null);

        job.setPostedOn(LocalDateTime.now());
        job.setPostedBy(admin);
        job.setTotalApplications(0);
        return ResponseEntity.ok(jobRepository.save(job));
    }

    @GetMapping("/job/{id}")
    public ResponseEntity<?> getJobDetails(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {

        if (!isAdmin(token)) return ResponseEntity.status(403).body("Access denied");
        return jobRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/applicants")
    public ResponseEntity<?> getAllApplicants(@RequestHeader("Authorization") String token) {
        if (!isAdmin(token)) return ResponseEntity.status(403).body("Access denied");
        List<User> applicants = userRepository.findAll().stream()
                .filter(u -> "Applicant".equalsIgnoreCase(u.getUserType()))
                .toList();
        return ResponseEntity.ok(applicants);
    }

    @GetMapping("/applicant/{id}")
    public ResponseEntity<?> getApplicantProfile(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {

        if (!isAdmin(token)) return ResponseEntity.status(403).body("Access denied");
        return profileRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
