package com.railbook.service;

import com.railbook.dto.SyncUserRequest;
import com.railbook.entity.User;
import com.railbook.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User syncUser(SyncUserRequest req) {
        return userRepository.findById(req.getUid())
                .map(existing -> {
                    existing.setName(req.getName());
                    existing.setPhotoUrl(req.getPhotoURL());
                    return userRepository.save(existing);
                })
                .orElseGet(() -> userRepository.save(
                        User.builder()
                                .firebaseUid(req.getUid())
                                .name(req.getName())
                                .email(req.getEmail())
                                .photoUrl(req.getPhotoURL())
                                .build()
                ));
    }
}