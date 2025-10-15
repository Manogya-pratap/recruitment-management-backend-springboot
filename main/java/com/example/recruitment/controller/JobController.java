package com.example.recruitment.controller;

import com.example.recruitment.model.*;
import com.example.recruitment.repository.*;
import com.example.recruitment.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    @Autowired private JwtUtil jwtUtil;
    @Autowired private UserRepository userRepository;
    @Autowired private JobRepository jobRepository;
    @Autowired private JobApplicationRepository jobApplicationRepository;

    @GetMapping
    public ResponseEntity<?> getAllJobs(@RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(jobRepository.findAll());
    }

    @GetMapping("/apply")
    public ResponseEntity<?> applyJob(
            @RequestHeader("Authorization") String token,
            @RequestParam Long job_id) {

        String email = jwtUtil.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null || !"Applicant".equalsIgnoreCase(user.getUserType()))
            return ResponseEntity.status(403).body("Access denied");

        Job job = jobRepository.findById(job_id).orElse(null);
        if (job == null) return ResponseEntity.notFound().build();

        JobApplication application = JobApplication.builder()
                .applicant(user).job(job).build();
        jobApplicationRepository.save(application);

        job.setTotalApplications(job.getTotalApplications() + 1);
        jobRepository.save(job);

        return ResponseEntity.ok("Job applied successfully!");
    }
}
