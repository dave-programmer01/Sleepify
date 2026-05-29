package com.heraim.sleepify.service.impl;

import com.heraim.sleepify.dto.UpdateProfileRequest;
import com.heraim.sleepify.dto.UserProfileResponse;
import com.heraim.sleepify.entity.User;
import com.heraim.sleepify.exception.ResourceNotFoundException;
import com.heraim.sleepify.repository.UserRepository;
import com.heraim.sleepify.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implementation of UserService for profile management.
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Retrieves the profile of the authenticated user.
     *
     * @param email the user's email
     * @return UserProfileResponse
     */
    @Override
    public UserProfileResponse getProfile(String email) {
        User user = findByEmail(email);
        return toResponse(user);
    }

    /**
     * Updates the username of the authenticated user.
     *
     * @param email   the user's email
     * @param request the update request
     * @return updated UserProfileResponse
     */
    @Override
    public UserProfileResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = findByEmail(email);
        if (request.username() != null && !request.username().isBlank()) {
            user.setUsername(request.username());
        }
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        log.info("Updated profile for user: {}", email);
        return toResponse(user);
    }

    /**
     * Deletes the account of the authenticated user.
     *
     * @param email the user's email
     */
    @Override
    public void deleteAccount(String email) {
        User user = findByEmail(email);
        userRepository.delete(user);
        log.info("Deleted account for user: {}", email);
    }

    private User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private UserProfileResponse toResponse(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getTargetSleepTime(),
                user.getTargetWakeTime(),
                user.isPhoneLockEnabled(),
                user.isMusicEnabled(),
                user.getSelectedPlaylistId(),
                user.getCreatedAt()
        );
    }
}
