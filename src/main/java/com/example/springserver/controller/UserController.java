package com.example.springserver.controller;

import com.example.springserver.exception.EmailAlreadyExistsException;
import com.example.springserver.exception.UserAlreadyExistsException;
import com.example.springserver.exception.UserNotFoundException;
import com.example.springserver.repository.UserRepository;
import com.example.springserver.repository.entity.*;
import com.example.springserver.service.UserService;
import com.example.springserver.service.implementation.BlockServiceImpl;
import com.example.springserver.service.implementation.EmailService;
import jakarta.transaction.Transactional;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.io.ByteArrayOutputStream;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/users")
public class UserController {


    private final UserService userService;

    private EmailService emailService;

    private final BlockServiceImpl blockService;

    private final RestTemplate restTemplate;

    private final UserRepository userRepository;

    public UserController(UserService us, RestTemplateBuilder builder, EmailService emailService, BlockServiceImpl blockService, UserRepository userRepository) {
        this.userService = us;
        this.emailService = emailService;
        this.restTemplate = builder.build();
        this.blockService = blockService;
        this.userRepository = userRepository;
    }

    @Transactional
    @PostMapping
    public ResponseEntity<String> addUser(@RequestBody User user) {
        try {
            userService.addUser(user.getUsername(), user.getEmail(), user.getPassword());
            return ResponseEntity.status(HttpStatus.CREATED).body("User created successfully!");
        } catch (UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (EmailAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Server error!");
        }
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.status(HttpStatus.OK).body("User deleted!");
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Server error!");
        }
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            return ResponseEntity.status(HttpStatus.OK).body(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id);
            return ResponseEntity.status(HttpStatus.OK).body(user);
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @Transactional
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginDTO loginRequest) {
        String email = loginRequest.getEmail();
        String password = loginRequest.getPassword();

        boolean isAuthenticated = userService.authenticate(email, password);

        if (isAuthenticated) {
            return ResponseEntity.ok("OK");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email sau parola incorecta");
        }
    }

    @Transactional
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterDTO registerRequest) {
        try {
            String email = registerRequest.getEmail();
            String password = registerRequest.getPassword();
            String username = registerRequest.getUsername();

            userService.addUser(username, email, password);
            return ResponseEntity.ok("User registered successfully");
        } catch (UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User already exists!");
        } catch (EmailAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email is linked to another account!");
        }
    }

    @Transactional
    @PostMapping("/send-verif-code")
    public ResponseEntity<String> sendVerificationCode(@RequestBody EmailDTO email) {
        try {
            String code = emailService.sendVerificationCode(email.getEmail());
            return ResponseEntity.ok(code);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error sending email: " + e.getMessage());
        }
    }

    @Transactional
    @PutMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPassDTO request) {
        try {
            userService.resetPassword(request.getEmail(), request.getPassword());
            return ResponseEntity.ok("Password changed with succes!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/images")
    public ResponseEntity<byte[]> downloadFixedSeriesAsZip(@PathVariable Long id) {
        String orthancUrl = "http://localhost:8042";

        ResponseEntity<List> response = restTemplate.getForEntity(
                orthancUrl + "/series", List.class);
        List<String> allSeriesIds = response.getBody();

        if (allSeriesIds == null || allSeriesIds.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        List<User> allUsers = userRepository.findAll();
        Long targetUserId = id;


        int userIndex = -1;
        for (int i = 0; i < allUsers.size(); i++) {
            if (allUsers.get(i).getId().equals(targetUserId)) {
                userIndex = i;
                break;
            }
        }

        if (userIndex == -1) {
            throw new RuntimeException("User not found in userRepository");
        }

        blockService.addBlock(String.format("action=download, userId=%d, seriesIdIndex=%d", id, userIndex));

        String seriesId = allSeriesIds.get(userIndex);

        try {
            ResponseEntity<List> instancesRes = restTemplate.getForEntity(
                    orthancUrl + "/series/" + seriesId + "/instances", List.class);
            List<Map<String, Object>> instances = instancesRes.getBody();

            if (instances == null || instances.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
            ZipOutputStream zipOut = new ZipOutputStream(byteStream);

            int limit = Math.min(20, instances.size());
            for (int i = 0; i < limit; i++) {
                Map<String, Object> instanceObj = instances.get(i);
                String instanceId = (String) instanceObj.get("ID");

                byte[] dcm = restTemplate.getForObject(
                        orthancUrl + "/instances/" + instanceId + "/file", byte[].class);

                ZipEntry zipEntry = new ZipEntry(instanceId + ".dcm");
                zipOut.putNextEntry(zipEntry);
                zipOut.write(dcm);
                zipOut.closeEntry();
            }

            zipOut.close();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.set(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=Imagini.zip");

            return new ResponseEntity<>(byteStream.toByteArray(), headers, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/{id}/upload-image")
    public ResponseEntity<String> uploadImageToOrthanc(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        String orthancUrl = "http://localhost:8042";

        ResponseEntity<List> response = restTemplate.getForEntity(
                orthancUrl + "/series", List.class);
        List<String> allSeriesIds = response.getBody();

        if (allSeriesIds == null || allSeriesIds.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No series found in Orthanc.");
        }

        List<User> allUsers = userRepository.findAll();

        int userIndex = -1;
        for (int i = 0; i < allUsers.size(); i++) {
            if (allUsers.get(i).getId().equals(id)) {
                userIndex = i;
                break;
            }
        }

        if (userIndex == -1 || userIndex >= allSeriesIds.size()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found or invalid index.");
        }

        System.out.println("UPLOAD BLOCK SALVAT");
        blockService.addBlock(String.format("action=upload, userId=%d, seriesIdIndex=%d", id, userIndex));
        String targetSeriesId = allSeriesIds.get(userIndex);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            HttpEntity<byte[]> requestEntity = new HttpEntity<>(file.getBytes(), headers);

            ResponseEntity<String> uploadResponse = restTemplate.postForEntity(
                    orthancUrl + "/instances", requestEntity, String.class);

            if (uploadResponse.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.ok("Image uploaded to Orthanc. Note: real series association depends on DICOM tags.");
            } else {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                        .body("Upload failed.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Upload error: " + e.getMessage());
        }
    }



}
