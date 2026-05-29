package com.heraim.sleepify.service;

import com.heraim.sleepify.dto.UpdateProfileRequest;
import com.heraim.sleepify.dto.UserProfileResponse;

/**
 * Service interface for user profile operations.
 */
public interface UserService {

    /**
     * Retrieves the profile of the currently authenticated user.
     *
     * @param email the authenticated user's email
     * @return UserProfileResponse with profile data
     */
    UserProfileResponse getProfile(String email);

    /**
     * Updates the profile of the currently authenticated user.
     *
     * @param email   the authenticated user's email
     * @param request the update request
     * @return updated UserProfileResponse
     */
    UserProfileResponse updateProfile(String email, UpdateProfileRequest request);

    /**
     * Deletes the account of the currently authenticated user.
     *
     * @param email the authenticated user's email
     */
    void deleteAccount(String email);
}
