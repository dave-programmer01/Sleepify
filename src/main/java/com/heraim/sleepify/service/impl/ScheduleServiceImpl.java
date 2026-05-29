package com.heraim.sleepify.service.impl;

import com.heraim.sleepify.dto.ScheduleRequest;
import com.heraim.sleepify.dto.UserProfileResponse;
import com.heraim.sleepify.entity.User;
import com.heraim.sleepify.exception.ResourceNotFoundException;
import com.heraim.sleepify.repository.UserRepository;
import com.heraim.sleepify.service.ScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implementation of ScheduleService for managing user sleep schedules.
 */
@Service
public class ScheduleServiceImpl implements ScheduleService {

    private static final Logger log = LoggerFactory.getLogger(ScheduleServiceImpl.class);

    private final UserRepository userRepository;

    public ScheduleServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Retrieves the sleep schedule for the authenticated user.
     *
     * @param email the user's email
     * @return UserProfileResponse with schedule fields
     */
    @Override
    public UserProfileResponse getSchedule(String email) {
        User user = findByEmail(email);
        return toResponse(user);
    }

    /**
     * Updates the sleep schedule for the authenticated user.
     *
     * @param email   the user's email
     * @param request the schedule update request
     * @return updated UserProfileResponse
     */
    @Override
    public UserProfileResponse updateSchedule(String email, ScheduleRequest request) {
        User user = findByEmail(email);
        user.setTargetSleepTime(request.targetSleepTime());
        user.setTargetWakeTime(request.targetWakeTime());
        user.setPhoneLockEnabled(request.phoneLockEnabled());
        user.setMusicEnabled(request.musicEnabled());
        user.setSelectedPlaylistId(request.selectedPlaylistId());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        log.info("Updated sleep schedule for user: {}", email);
        return toResponse(user);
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
