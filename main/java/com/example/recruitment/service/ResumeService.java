package com.example.recruitment.service;
import com.example.recruitment.model.Profile;
import com.example.recruitment.model.JobApplication;
import com.example.recruitment.model.User;
import com.example.recruitment.repository.ProfileRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;

@Service
public class ResumeService {

    @Autowired private ProfileRepository profileRepository;

    public Profile extractAndSaveResume(String filePath, User user) {
        try {
            File file = new File(filePath);
            byte[] bytes = Files.readAllBytes(file.toPath());

            URL url = new URL("https://api.apilayer.com/resume_parser/upload");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/octet-stream");
            conn.setRequestProperty("apikey", "0bWeisRWoLj3UdXt3MXMSMWptYFIpQfS");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(bytes);
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String response = br.readLine();
            JSONObject json = new JSONObject(response);

            Profile profile = Profile.builder()
                    .applicant(user)
                    .resumeFileAddress(filePath)
                    .skills(json.optJSONArray("skills").toString())
                    .education(json.optJSONArray("education").toString())
                    .experience(json.optJSONArray("experience").toString())
                    .name(json.optString("name"))
                    .email(json.optString("email"))
                    .phone(json.optString("phone"))
                    .build();

            return profileRepository.save(profile);
        } catch (Exception e) {
            throw new RuntimeException("Resume processing failed: " + e.getMessage());
        }
    }
}
