CREATE DATABASE IF NOT EXISTS the_last_room
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE the_last_room;

-- Profil lokal pemain. Satu profil default digunakan oleh instalasi game ini.
CREATE TABLE IF NOT EXISTS player_profiles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    player_name VARCHAR(40) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Setiap nama slot adalah perjalanan cerita yang berdiri sendiri.
-- Tidak ada batas tiga slot; pemain dapat membuat banyak save.
CREATE TABLE IF NOT EXISTS save_slots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL,
    slot_name VARCHAR(60) NOT NULL,
    room_name VARCHAR(20) NOT NULL,
    state_data LONGTEXT NOT NULL,
    saved_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_save_slots_player FOREIGN KEY (player_id)
        REFERENCES player_profiles(id) ON DELETE CASCADE,
    CONSTRAINT uq_player_slot UNIQUE (player_id, slot_name)
);

CREATE INDEX idx_save_slots_recent ON save_slots(player_id, saved_at DESC);
