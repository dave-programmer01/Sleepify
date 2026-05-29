package com.heraim.sleepify.service;

import com.heraim.sleepify.dto.StatsSummaryResponse;
import com.heraim.sleepify.dto.StreakResponse;
import com.heraim.sleepify.entity.SleepSession;
import com.heraim.sleepify.entity.User;
import com.heraim.sleepify.repository.SleepSessionRepository;
import com.heraim.sleepify.repository.UserRepository;
import com.heraim.sleepify.service.impl.StatsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock
    private SleepSessionRepository sessionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private StatsServiceImpl statsService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id("user1")
                .email("user@example.com")
                .targetSleepTime("22:30")
                .targetWakeTime("06:30")
                .build();
    }

    @Test
    void getSummary_noSessions_returnsZeros() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(sessionRepository.findByUserIdOrderByCreatedAtDesc(anyString())).thenReturn(List.of());

        StatsSummaryResponse summary = statsService.getSummary("user@example.com");

        assertThat(summary.totalSessions()).isEqualTo(0);
        assertThat(summary.averageQualityScore()).isEqualTo(0);
    }

    @Test
    void getSummary_withSessions_calculatesCorrectly() {
        LocalDateTime scheduled = LocalDateTime.of(2024, 1, 15, 22, 30);
        LocalDateTime actual = LocalDateTime.of(2024, 1, 15, 22, 45); // 15 min late (within 30)

        SleepSession s1 = SleepSession.builder()
                .userId("user1").durationMinutes(480).sleepQualityScore(8)
                .sleepDebtMinutes(0).scheduledSleepTime(scheduled).actualSleepTime(actual)
                .createdAt(LocalDateTime.now()).build();
        SleepSession s2 = SleepSession.builder()
                .userId("user1").durationMinutes(420).sleepQualityScore(6)
                .sleepDebtMinutes(60).scheduledSleepTime(scheduled).actualSleepTime(actual)
                .createdAt(LocalDateTime.now()).build();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(sessionRepository.findByUserIdOrderByCreatedAtDesc(anyString())).thenReturn(List.of(s1, s2));

        StatsSummaryResponse summary = statsService.getSummary("user@example.com");

        assertThat(summary.totalSessions()).isEqualTo(2);
        assertThat(summary.averageSleepDurationMinutes()).isEqualTo(450.0);
        assertThat(summary.averageQualityScore()).isEqualTo(7.0);
        assertThat(summary.bestSleepScore()).isEqualTo(8);
        assertThat(summary.worstSleepScore()).isEqualTo(6);
        assertThat(summary.consistencyScore()).isEqualTo(100.0);
    }

    @Test
    void getStreak_noSessions_returnsZero() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(sessionRepository.findByUserIdOrderByCreatedAtDesc(anyString())).thenReturn(List.of());

        StreakResponse streak = statsService.getStreak("user@example.com");

        assertThat(streak.currentStreak()).isEqualTo(0);
        assertThat(streak.longestStreak()).isEqualTo(0);
    }

    @Test
    void getStreak_consecutiveDays_calculatesLongestStreak() {
        LocalDateTime scheduled = LocalDateTime.of(2024, 1, 15, 22, 30);
        LocalDateTime actual = LocalDateTime.of(2024, 1, 15, 22, 45);

        // 3 consecutive qualifying sessions
        SleepSession s1 = SleepSession.builder().userId("user1").sleepQualityScore(7)
                .scheduledSleepTime(scheduled).actualSleepTime(actual)
                .createdAt(LocalDateTime.now().minusDays(2)).build();
        SleepSession s2 = SleepSession.builder().userId("user1").sleepQualityScore(8)
                .scheduledSleepTime(scheduled).actualSleepTime(actual)
                .createdAt(LocalDateTime.now().minusDays(1)).build();
        SleepSession s3 = SleepSession.builder().userId("user1").sleepQualityScore(6)
                .scheduledSleepTime(scheduled).actualSleepTime(actual)
                .createdAt(LocalDateTime.now()).build();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(sessionRepository.findByUserIdOrderByCreatedAtDesc(anyString()))
                .thenReturn(List.of(s3, s2, s1));

        StreakResponse streak = statsService.getStreak("user@example.com");

        assertThat(streak.longestStreak()).isGreaterThanOrEqualTo(3);
    }
}
