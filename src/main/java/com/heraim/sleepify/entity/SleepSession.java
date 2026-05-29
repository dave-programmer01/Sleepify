package com.heraim.sleepify.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "sleep_sessions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@CompoundIndexes({
        @CompoundIndex(name = "userId_createdAt", def = "{'userId': 1, 'createdAt': -1}")
})
public class SleepSession {
    @Id
    private String id;

    @Indexed
    private String userId;

    private LocalDateTime scheduledSleepTime;
    private LocalDateTime actualSleepTime;
    private LocalDateTime actualWakeTime;

    private int sleepQualityScore;
    private int durationMinutes;
    private long sleepDebtMinutes;

    private boolean phoneLocked;
    private boolean musicPlayed;

    private String notes;

    private LocalDateTime createdAt;
}
