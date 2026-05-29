package com.heraim.sleepify.service;

import com.heraim.sleepify.dto.LogSessionRequest;
import com.heraim.sleepify.dto.SleepSessionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for sleep session operations.
 */
public interface SleepSessionService {

    /**
     * Logs a completed sleep session for the authenticated user.
     *
     * @param email   the user's email
     * @param request the session log request
     * @return SleepSessionResponse with calculated fields
     */
    SleepSessionResponse logSession(String email, LogSessionRequest request);

    /**
     * Retrieves a paginated list of sleep sessions for the authenticated user.
     *
     * @param email    the user's email
     * @param pageable pagination parameters
     * @return page of SleepSessionResponse
     */
    Page<SleepSessionResponse> getSessions(String email, Pageable pageable);

    /**
     * Retrieves a single sleep session by ID for the authenticated user.
     *
     * @param email     the user's email
     * @param sessionId the session ID
     * @return SleepSessionResponse
     */
    SleepSessionResponse getSession(String email, String sessionId);

    /**
     * Deletes a sleep session by ID for the authenticated user.
     *
     * @param email     the user's email
     * @param sessionId the session ID
     */
    void deleteSession(String email, String sessionId);
}
