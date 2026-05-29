package com.heraim.sleepify.service;

import com.heraim.sleepify.dto.ScheduleRequest;
import com.heraim.sleepify.dto.UserProfileResponse;

/**
 * Service interface for sleep schedule operations.
 */
public interface ScheduleService {

    /**
     * Retrieves the sleep schedule settings for the authenticated user.
     *
     * @param email the user's email
     * @return UserProfileResponse containing schedule fields
     */
    UserProfileResponse getSchedule(String email);

    /**
     * Updates the sleep schedule settings for the authenticated user.
     *
     * @param email   the user's email
     * @param request the schedule update request
     * @return updated UserProfileResponse
     */
    UserProfileResponse updateSchedule(String email, ScheduleRequest request);
}
