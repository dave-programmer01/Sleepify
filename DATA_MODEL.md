# Data Model

## Entity Relationship Overview

Sleepify uses three MongoDB collections. The relationships are reference-based (no embedded joins):

| Collection       | Relates To         | Relationship                                      |
|------------------|--------------------|---------------------------------------------------|
| `users`          | `sleep_sessions`   | One user → many sleep sessions (via `userId`)     |
| `users`          | `playlists`        | One user → one selected playlist (via `selectedPlaylistId`) |
| `sleep_sessions` | `users`            | Each session belongs to one user (via `userId`)   |
| `playlists`      | `tracks`           | One playlist embeds many tracks                   |

---

## Collection: `users`

Stores user account data and sleep schedule settings.

| Field               | Type          | Description                                          |
|---------------------|---------------|------------------------------------------------------|
| `_id`               | String        | MongoDB document ID                                  |
| `email`             | String        | Unique email address (indexed, unique)               |
| `username`          | String        | Display name (3–30 characters)                       |
| `passwordHash`      | String        | BCrypt-hashed password (strength 12)                 |
| `targetSleepTime`   | String        | Target sleep time in `HH:mm` format, e.g. `"22:30"` |
| `targetWakeTime`    | String        | Target wake time in `HH:mm` format, e.g. `"06:30"`  |
| `phoneLockEnabled`  | Boolean       | Whether phone lock is enabled at sleep time          |
| `musicEnabled`      | Boolean       | Whether lo-fi music plays at sleep time              |
| `selectedPlaylistId`| String        | Reference to chosen `playlists` document             |
| `refreshTokenHash`  | String        | BCrypt-hashed refresh token (nulled on logout)       |
| `createdAt`         | LocalDateTime | Account creation timestamp                           |
| `updatedAt`         | LocalDateTime | Last profile update timestamp                        |

**Indexes:**
- `email` — unique index for fast lookup and duplicate prevention

---

## Collection: `sleep_sessions`

Stores individual sleep session records logged by users.

| Field               | Type          | Description                                                  |
|---------------------|---------------|--------------------------------------------------------------|
| `_id`               | String        | MongoDB document ID                                          |
| `userId`            | String        | Reference to `users._id`                                     |
| `scheduledSleepTime`| LocalDateTime | User's target sleep time resolved to the session's date      |
| `actualSleepTime`   | LocalDateTime | When the user actually fell asleep (client-reported)         |
| `actualWakeTime`    | LocalDateTime | When the user actually woke up (client-reported)             |
| `sleepQualityScore` | Integer       | Self-reported quality score from 1 to 10                     |
| `durationMinutes`   | Integer       | Calculated: `actualWakeTime - actualSleepTime` in minutes    |
| `sleepDebtMinutes`  | Long          | Calculated: `targetDuration - durationMinutes` (can be negative if overslept) |
| `phoneLocked`       | Boolean       | Whether phone lock was triggered                             |
| `musicPlayed`       | Boolean       | Whether lo-fi music played                                   |
| `notes`             | String        | Optional user notes                                          |
| `createdAt`         | LocalDateTime | Session creation timestamp                                   |

**Indexes:**
- `userId` — for user-scoped queries
- `userId + createdAt` (compound, descending) — for efficient time-range queries and pagination

---

## Collection: `playlists`

Stores lo-fi music playlists with embedded tracks.

| Field          | Type          | Description                                    |
|----------------|---------------|------------------------------------------------|
| `_id`          | String        | MongoDB document ID                            |
| `name`         | String        | Playlist name, e.g. `"Rainy Night Lo-Fi"`      |
| `description`  | String        | Short description of the playlist              |
| `coverImageUrl`| String        | URL to the playlist cover image                |
| `tracks`       | List\<Track\> | Embedded list of track documents               |
| `isDefault`    | Boolean       | Whether this is a pre-loaded admin playlist    |

**Indexes:**
- `isDefault` — for quickly fetching default playlists

---

## Embedded Document: `Track`

Embedded within `playlists.tracks`. Not a standalone collection.

| Field             | Type    | Description                        |
|-------------------|---------|------------------------------------|
| `title`           | String  | Track title                        |
| `artist`          | String  | Artist name                        |
| `audioUrl`        | String  | Hosted audio file URL              |
| `durationSeconds` | Integer | Track duration in seconds          |

---

## Index Summary

| Collection       | Field(s)              | Type              | Rationale                                         |
|------------------|-----------------------|-------------------|---------------------------------------------------|
| `users`          | `email`               | Unique            | Fast login lookup; prevents duplicate accounts    |
| `sleep_sessions` | `userId`              | Single field      | Scopes all queries to the authenticated user      |
| `sleep_sessions` | `userId + createdAt`  | Compound DESC     | Efficient pagination and time-range filtering     |
| `playlists`      | `isDefault`           | Single field      | Quick retrieval of pre-loaded admin playlists     |
