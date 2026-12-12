package dao;

import database.DatabaseConnection;
import exception.DatabaseException;
import model.SaveSlot;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DAO untuk membuat, membaca, menimpa, dan menghapus slot progress. */
public class SaveSlotDAO {
    private int ensurePlayer(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO player_profiles(player_name) VALUES (?) " +
                "ON DUPLICATE KEY UPDATE id=LAST_INSERT_ID(id)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, "Player");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM player_profiles WHERE player_name=?")) {
            ps.setString(1, "Player");
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        }
        throw new SQLException("Profil pemain tidak dapat dibuat.");
    }

    public List<SaveSlot> findAll() {
        String sql = "SELECT id, slot_name, room_name, saved_at, state_data FROM save_slots ORDER BY saved_at DESC";
        List<SaveSlot> result = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(new SaveSlot(rs.getInt("id"), rs.getString("slot_name"),
                    rs.getString("room_name"), rs.getTimestamp("saved_at").toLocalDateTime(), rs.getString("state_data")));
            return result;
        } catch (SQLException ex) { throw new DatabaseException("Gagal membaca daftar save.", ex); }
    }

    /** Menyimpan slot baru atau menimpa slot dengan nama yang sama. */
    public void save(String slotName, String roomName, String stateData) {
        String sql = "INSERT INTO save_slots(player_id, slot_name, room_name, state_data, saved_at) " +
                "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP) ON DUPLICATE KEY UPDATE " +
                "room_name=VALUES(room_name), state_data=VALUES(state_data), saved_at=CURRENT_TIMESTAMP";
        try (Connection c = DatabaseConnection.getConnection()) {
            int playerId = ensurePlayer(c);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, playerId); ps.setString(2, slotName); ps.setString(3, roomName); ps.setString(4, stateData);
                ps.executeUpdate();
            }
        } catch (SQLException ex) { throw new DatabaseException("Gagal menyimpan progress permainan.", ex); }
    }

    public void delete(int id) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM save_slots WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException ex) { throw new DatabaseException("Gagal menghapus slot save.", ex); }
    }
}
