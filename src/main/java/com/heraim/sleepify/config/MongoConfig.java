package com.heraim.sleepify.config;

import com.heraim.sleepify.entity.Playlist;
import com.heraim.sleepify.entity.SleepSession;
import com.heraim.sleepify.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.CompoundIndexDefinition;
import org.springframework.data.mongodb.core.index.IndexOperations;

import org.bson.Document;

@Configuration
public class MongoConfig {

    private static final Logger log = LoggerFactory.getLogger(MongoConfig.class);

    private final MongoTemplate mongoTemplate;

    public MongoConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initIndexes() {
        log.info("Initializing MongoDB collections and indexes...");

        // users: unique index on email
        ensureCollection(User.class, "users");
        IndexOperations userIdx = mongoTemplate.indexOps(User.class);
        userIdx.createIndex(new Index().on("email", Sort.Direction.ASC).unique().named("email_unique"));

        // sleep_sessions: indexes on userId and compound userId+createdAt
        ensureCollection(SleepSession.class, "sleep_sessions");
        IndexOperations sessionIdx = mongoTemplate.indexOps(SleepSession.class);
        sessionIdx.createIndex(new Index().on("userId", Sort.Direction.ASC).named("userId_idx"));
        sessionIdx.createIndex(new CompoundIndexDefinition(
                new Document("userId", 1).append("createdAt", -1)).named("userId_createdAt_idx"));

        // playlists: index on isDefault
        ensureCollection(Playlist.class, "playlists");
        IndexOperations playlistIdx = mongoTemplate.indexOps(Playlist.class);
        playlistIdx.createIndex(new Index().on("isDefault", Sort.Direction.ASC).named("isDefault_idx"));

        log.info("MongoDB collections and indexes initialized successfully.");
    }

    private void ensureCollection(Class<?> entityClass, String collectionName) {
        if (!mongoTemplate.collectionExists(entityClass)) {
            mongoTemplate.createCollection(entityClass);
            log.info("Created collection: {}", collectionName);
        } else {
            log.info("Collection already exists: {}", collectionName);
        }
    }
}
