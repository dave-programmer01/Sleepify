package com.heraim.sleepify.service;

import com.heraim.sleepify.dto.LogSessionRequest;
import com.heraim.sleepify.dto.SleepSessionResponse;
import com.heraim.sleepify.entity.SleepSession;
import com.heraim.sleepify.entity.User;
import com.heraim.sleepify.exception.ResourceNotFoundException;
import com.heraim.sleepify.repository.SleepSessionRepository;
import com.heraim.sleepify.repository.UserRepository;
import com.heraim.sleepify.service.impl.SleepSessionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SleepSessionServiceTest {

    @Mock
    private SleepSessionRepository sessionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SleepSessionServiceImpl sleepSessionService;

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
    void logSession_calculatesDurationCorrectly() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(sessionRepository.save(any(SleepSession.class))).thenAnswer(inv -> inv.getArgument(0));

        LogSessionRequest request = new LogSessionRequest(
                LocalDateTime.of(2024, 1, 15, 23, 10),
                LocalDateTime.of(2024, 1, 16, 6, 45),
                8, true, true, "Good sleep"
        );

        SleepSessionResponse response = sleepSessionService.logSession("user@example.com", request);

        assertThat(response.durationMinutes()).isEqualTo(455); // 7h35m
        assertThat(response.sleepQualityScore()).isEqualTo(8);
        assertThat(response.phoneLocked()).isTrue();
        assertThat(response.musicPlayed()).isTrue();
    }

    @Test
    void logSession_calculatesSleepDebtCorrectly() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(sessionRepository.save(any(SleepSession.class))).thenAnswer(inv -> inv.getArgument(0));

        // Target: 22:30 -> 06:30 = 480 min. Actual: 23:10 -> 06:45 = 455 min. Debt = 25 min
        LogSessionRequest request = new LogSessionRequest(
                LocalDateTime.of(2024, 1, 15, 23, 10),
                LocalDateTime.of(2024, 1, 16, 6, 45),
                8, true, true, null
        );

        SleepSessionResponse response = sleepSessionService.logSession("user@example.com", request);

        assertThat(response.sleepDebtMinutes()).isEqualTo(25);
    }

    @Test
    void calculateTargetDuration_overnightWrap() {
        long duration = sleepSessionService.calculateTargetDuration("22:30", "06:30");
        assertThat(duration).isEqualTo(480);
    }

    @Test
    void calculateTargetDuration_sameDaySchedule() {
        long duration = sleepSessionService.calculateTargetDuration("00:00", "08:00");
        assertThat(duration).isEqualTo(480);
    }

    @Test
    void calculateTargetDuration_nullValues_returnsZero() {
        long duration = sleepSessionService.calculateTargetDuration(null, null);
        assertThat(duration).isEqualTo(0);
    }

    @Test
    void getSession_notFound_throwsResourceNotFoundException() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(sessionRepository.findByIdAndUserId(anyString(), anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sleepSessionService.getSession("user@example.com", "nonexistent"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
