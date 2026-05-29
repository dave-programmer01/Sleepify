package com.heraim.sleepify.service.impl;

import com.heraim.sleepify.dto.SleepSessionResponse;
import com.heraim.sleepify.dto.StatsSummaryResponse;
import com.heraim.sleepify.dto.StreakResponse;
import com.heraim.sleepify.entity.SleepSession;
import com.heraim.sleepify.entity.User;
import com.heraim.sleepify.exception.ResourceNotFoundException;
import com.heraim.sleepify.repository.SleepSessionRepository;
import com.heraim.sleepify.repository.UserRepository;
import com.heraim.sleepify.service.StatsService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of StatsService providing aggregated sleep statistics and streak calculations.
 */
@Service
public class StatsServiceImpl implements StatsService {

    private final SleepSessionRepository sessionRepository;
    private final UserRepository userRepository;

    public StatsServiceImpl(SleepSessionRepository sessionRepository,
                            UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    /**
     * Returns aggregated sleep statistics for the authenticated user.
     *
     * @param email the user's email
     * @return StatsSummaryResponse with averages, totals, and consistency score
     */
    @Override
    public StatsSummaryResponse getSummary(String email) {
        User user = findUserByEmail(email);
        List<SleepSession> sessions = sessionRepository.findByUserIdOrderByCreatedAtDesc(user.getId());

        if (sessions.isEmpty()) {
            return new StatsSummaryResponse(0, 0, 0, 0, 0, 0, 0);
        }

        long totalSessions = sessions.size();
        double avgDuration = sessions.stream()
                .mapToInt(SleepSession::getDurationMinutes)
                .average().orElse(0);
        double avgQuality = sessions.stream()
                .mapToInt(SleepSession::getSleepQualityScore)
                .average().orElse(0);
        long totalDebt = sessions.stream()
                .mapToLong(SleepSession::getSleepDebtMinutes)
                .sum();
        int best = sessions.stream()
                .mapToInt(SleepSession::getSleepQualityScore)
                .max().orElse(0);
        int worst = sessions.stream()
                .mapToInt(SleepSession::getSleepQualityScore)
                .min().orElse(0);

        long consistentCount = sessions.stream()
                .filter(s -> s.getScheduledSleepTime() != null && s.getActualSleepTime() != null)
                .filter(s -> Math.abs(ChronoUnit.MINUTES.between(
                        s.getScheduledSleepTime(), s.getActualSleepTime())) <= 30)
                .count();
        double consistencyScore = (double) consistentCount / totalSessions * 100;

        return new StatsSummaryResponse(totalSessions, avgDuration, avgQuality,
                totalDebt, best, worst, consistencyScore);
    }

    /**
     * Returns the current and longest sleep streak for the authenticated user.
     * A qualifying session has quality >= 5 and sleep offset <= 45 minutes from target.
     *
     * @param email the user's email
     * @return StreakResponse with current and longest streak
     */
    @Override
    public StreakResponse getStreak(String email) {
        User user = findUserByEmail(email);
        List<SleepSession> sessions = sessionRepository.findByUserIdOrderByCreatedAtDesc(user.getId());

        if (sessions.isEmpty()) {
            return new StreakResponse(0, 0);
        }

        // Group qualifying sessions by date
        List<LocalDate> qualifyingDates = sessions.stream()
                .filter(s -> s.getSleepQualityScore() >= 5)
                .filter(s -> s.getScheduledSleepTime() != null && s.getActualSleepTime() != null)
                .filter(s -> Math.abs(ChronoUnit.MINUTES.between(
                        s.getScheduledSleepTime(), s.getActualSleepTime())) <= 45)
                .map(s -> s.getCreatedAt().toLocalDate())
                .distinct()
                .sorted((a, b) -> b.compareTo(a)) // DESC
                .collect(Collectors.toList());

        if (qualifyingDates.isEmpty()) {
            return new StreakResponse(0, 0);
        }

        // Calculate current streak (from today or yesterday backward)
        int currentStreak = 0;
        LocalDate today = LocalDate.now();
        LocalDate expected = qualifyingDates.get(0);

        // Only count current streak if the most recent qualifying day is today or yesterday
        if (!expected.isEqual(today) && !expected.isEqual(today.minusDays(1))) {
            currentStreak = 0;
        } else {
            for (LocalDate date : qualifyingDates) {
                if (date.isEqual(expected)) {
                    currentStreak++;
                    expected = expected.minusDays(1);
                } else {
                    break;
                }
            }
        }

        // Calculate longest streak
        int longestStreak = 0;
        int streak = 1;
        for (int i = 1; i < qualifyingDates.size(); i++) {
            if (qualifyingDates.get(i - 1).minusDays(1).isEqual(qualifyingDates.get(i))) {
                streak++;
            } else {
                longestStreak = Math.max(longestStreak, streak);
                streak = 1;
            }
        }
        longestStreak = Math.max(longestStreak, streak);

        return new StreakResponse(currentStreak, longestStreak);
    }

    /**
     * Returns the last 7 days of session data for the authenticated user.
     *
     * @param email the user's email
     * @return list of SleepSessionResponse for the last 7 days
     */
    @Override
    public List<SleepSessionResponse> getWeekly(String email) {
        User user = findUserByEmail(email);
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        return sessionRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .filter(s -> s.getCreatedAt() != null && s.getCreatedAt().isAfter(sevenDaysAgo))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private SleepSessionResponse toResponse(SleepSession s) {
        return new SleepSessionResponse(
                s.getId(), s.getUserId(), s.getScheduledSleepTime(),
                s.getActualSleepTime(), s.getActualWakeTime(),
                s.getSleepQualityScore(), s.getDurationMinutes(), s.getSleepDebtMinutes(),
                s.isPhoneLocked(), s.isMusicPlayed(), s.getNotes(), s.getCreatedAt()
        );
    }
}
