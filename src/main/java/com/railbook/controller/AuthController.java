package com.railbook.controller;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import com.railbook.dto.ApiResponse;
import com.railbook.dto.SyncUserRequest;
import com.railbook.entity.User;
import com.railbook.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @Value("${admin.email}")
    private String adminEmail;

    // Called after Firebase login — syncs user + returns isAdmin
    @PostMapping("/sync")
    public ResponseEntity<ApiResponse<Map<String, Object>>> syncUser(
            @RequestBody SyncUserRequest req
    ) {
        User user = userService.syncUser(req);

        // If this email is the admin email — set admin claim in Firebase
        boolean isAdmin = adminEmail.equalsIgnoreCase(req.getEmail());
        if (isAdmin) {
            try {
                // Find Firebase user by email and set admin claim
                com.google.firebase.auth.UserRecord firebaseUser =
                        FirebaseAuth.getInstance().getUserByEmail(req.getEmail());

                Map<String, Object> claims = new HashMap<>(firebaseUser.getCustomClaims());
                if (!Boolean.TRUE.equals(claims.get("admin"))) {
                    claims.put("admin", true);
                    FirebaseAuth.getInstance().setCustomUserClaims(firebaseUser.getUid(), claims);
                }
            } catch (Exception e) {
                // Log but don't fail the sync
                System.err.println("Failed to set admin claim: " + e.getMessage());
            }
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("uid",     user.getFirebaseUid());
        resp.put("name",    user.getName());
        resp.put("email",   user.getEmail());
        resp.put("isAdmin", isAdmin);

        return ResponseEntity.ok(ApiResponse.ok("User synced", resp));
    }

    // Frontend polls this to check if current user is admin
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> me(Authentication auth) {
        String uid = (String) auth.getPrincipal();
        FirebaseToken token = (FirebaseToken) auth.getDetails();

        Map<String, Object> resp = new HashMap<>();
        resp.put("uid",     uid);
        resp.put("isAdmin", Boolean.TRUE.equals(token.getClaims().get("admin")));

        return ResponseEntity.ok(ApiResponse.ok(resp));
    }
}