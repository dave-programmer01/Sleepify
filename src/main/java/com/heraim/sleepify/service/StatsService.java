package com.heraim.sleepify.service;

import com.heraim.sleepify.dto.SleepSessionResponse;
import com.heraim.sleepify.dto.StatsSummaryResponse;
import com.heraim.sleepify.dto.StreakResponse;

import java.util.List;

/**
 * Service interface for sleep statistics operations.
 */
public interface StatsService {

    /**
     * Returns aggregated sleep statistics for the authenticated user.
     *
     * @param email the user's email
     * @return StatsSummaryResponse with averages, totals, and consistency score
     */
    StatsSummaryResponse getSummary(String email);

    /**
     * Returns the current and longest sleep streak for the authenticated user.
     *
     * @param email the user's email
     * @return StreakResponse with current and longest streak
     */
    StreakResponse getStreak(String email);

    /**
     * Returns the last 7 days of session data for the authenticated user.
     *
     * @param email the user's email
     * @return list of SleepSessionResponse for the last 7 days
     */
    List<SleepSessionResponse> getWeekly(String email);
}
