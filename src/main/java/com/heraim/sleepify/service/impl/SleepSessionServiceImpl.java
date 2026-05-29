package com.heraim.sleepify.service.impl;

import com.heraim.sleepify.dto.LogSessionRequest;
import com.heraim.sleepify.dto.SleepSessionResponse;
import com.heraim.sleepify.entity.SleepSession;
import com.heraim.sleepify.entity.User;
import com.heraim.sleepify.exception.ResourceNotFoundException;
import com.heraim.sleepify.repository.SleepSessionRepository;
import com.heraim.sleepify.repository.UserRepository;
import com.heraim.sleepify.service.SleepSessionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * Implementation of SleepSessionService with duration and sleep debt calculations.
 */
@Service
public class SleepSessionServiceImpl implements SleepSessionService {

    private static final Logger log = LoggerFactory.getLogger(SleepSessionServiceImpl.class);

    private final SleepSessionRepository sessionRepository;
    private final UserRepository userRepository;

    public SleepSessionServiceImpl(SleepSessionRepository sessionRepository,
                                   UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    /**
     * Logs a completed sleep session, calculating duration and sleep debt.
     *
     * @param email   the user's email
     * @param request the session log request
     * @return SleepSessionResponse with all calculated fields
     */
    @Override
    public SleepSessionResponse logSession(String email, LogSessionRequest request) {
        User user = findUserByEmail(email);

        int durationMinutes = (int) ChronoUnit.MINUTES.between(
                request.actualSleepTime(), request.actualWakeTime());

        long targetDurationMinutes = calculateTargetDuration(
                user.getTargetSleepTime(), user.getTargetWakeTime());

        long sleepDebtMinutes = targetDurationMinutes - durationMinutes;

        LocalDateTime scheduledSleepTime = resolveScheduledSleepTime(
                user.getTargetSleepTime(), request.actualSleepTime().toLocalDate());

        SleepSession session = SleepSession.builder()
                .userId(user.getId())
                .scheduledSleepTime(scheduledSleepTime)
                .actualSleepTime(request.actualSleepTime())
                .actualWakeTime(request.actualWakeTime())
                .sleepQualityScore(request.sleepQualityScore())
                .durationMinutes(durationMinutes)
                .sleepDebtMinutes(sleepDebtMinutes)
                .phoneLocked(request.phoneLocked())
                .musicPlayed(request.musicPlayed())
                .notes(request.notes())
                .createdAt(LocalDateTime.now())
                .build();

        sessionRepository.save(session);
        log.info("Logged sleep session for user: {}", email);
        return toResponse(session);
    }

    /**
     * Retrieves a paginated list of sessions for the authenticated user.
     *
     * @param email    the user's email
     * @param pageable pagination parameters
     * @return page of SleepSessionResponse
     */
    @Override
    public Page<SleepSessionResponse> getSessions(String email, Pageable pageable) {
        User user = findUserByEmail(email);
        return sessionRepository.findByUserId(user.getId(), pageable)
                .map(this::toResponse);
    }

    /**
     * Retrieves a single session by ID for the authenticated user.
     *
     * @param email     the user's email
     * @param sessionId the session ID
     * @return SleepSessionResponse
     */
    @Override
    public SleepSessionResponse getSession(String email, String sessionId) {
        User user = findUserByEmail(email);
        SleepSession session = sessionRepository.findByIdAndUserId(sessionId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));
        return toResponse(session);
    }

    /**
     * Deletes a session by ID for the authenticated user.
     *
     * @param email     the user's email
     * @param sessionId the session ID
     */
    @Override
    public void deleteSession(String email, String sessionId) {
        User user = findUserByEmail(email);
        SleepSession session = sessionRepository.findByIdAndUserId(sessionId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));
        sessionRepository.delete(session);
        log.info("Deleted session {} for user: {}", sessionId, email);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    /**
     * Calculates target sleep duration in minutes, handling overnight wrap.
     */
    public long calculateTargetDuration(String targetSleepTime, String targetWakeTime) {
        if (targetSleepTime == null || targetWakeTime == null) return 0;
        LocalTime sleep = LocalTime.parse(targetSleepTime);
        LocalTime wake = LocalTime.parse(targetWakeTime);
        long minutes = ChronoUnit.MINUTES.between(sleep, wake);
        if (minutes < 0) minutes += 24 * 60; // overnight wrap
        return minutes;
    }

    /**
     * Resolves the scheduled sleep time as a LocalDateTime on the given date.
     */
    public LocalDateTime resolveScheduledSleepTime(String targetSleepTime, LocalDate date) {
        if (targetSleepTime == null) return null;
        LocalTime time = LocalTime.parse(targetSleepTime);
        return LocalDateTime.of(date, time);
    }

    private SleepSessionResponse toResponse(SleepSession s) {
        return new SleepSessionResponse(
                s.getId(),
                s.getUserId(),
                s.getScheduledSleepTime(),
                s.getActualSleepTime(),
                s.getActualWakeTime(),
                s.getSleepQualityScore(),
                s.getDurationMinutes(),
                s.getSleepDebtMinutes(),
                s.isPhoneLocked(),
                s.isMusicPlayed(),
                s.getNotes(),
                s.getCreatedAt()
        );
    }
}
