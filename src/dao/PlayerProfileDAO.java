package dao;

import exception.DatabaseException;
import model.PlayerProfile;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnection;

/** DAO untuk operasi CRUD profil pemain. */
public class PlayerProfileDAO {
    /** Menambahkan profil dan mengembalikan objek dengan ID dari MySQL. */
    public PlayerProfile insert(PlayerProfile profile) {
        String sql = "INSERT INTO player_profiles (player_name) VALUES (?)";
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, profile.getPlayerName()); ps.executeUpdate();
            try (ResultSet keys=ps.getGeneratedKeys()) { if(keys.next()) profile.setId(keys.getInt(1)); }
            return profile;
        } catch(SQLException ex) { throw new DatabaseException("Profil pemain gagal disimpan.", ex); }
    }
    /** Mengambil satu profil berdasarkan ID. */
    public PlayerProfile findById(int id) {
        String sql="SELECT id, player_name FROM player_profiles WHERE id=?";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1,id); try(ResultSet rs=ps.executeQuery()) { return rs.next()?new PlayerProfile(rs.getInt("id"),rs.getString("player_name")):null; }
        } catch(SQLException ex) { throw new DatabaseException("Profil pemain gagal dibaca.",ex); }
    }
    /** Mengambil seluruh profil, diurutkan berdasarkan nama. */
    public List<PlayerProfile> findAll() {
        List<PlayerProfile> rows=new ArrayList<>(); String sql="SELECT id, player_name FROM player_profiles ORDER BY player_name";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()) {
            while(rs.next()) rows.add(new PlayerProfile(rs.getInt("id"),rs.getString("player_name")));
            return rows;
        } catch(SQLException ex) { throw new DatabaseException("Daftar profil gagal dibaca.",ex); }
    }
    /** Memperbarui nama profil berdasarkan ID. */
    public boolean update(PlayerProfile profile) {
        String sql="UPDATE player_profiles SET player_name=? WHERE id=?";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setString(1,profile.getPlayerName()); ps.setInt(2,profile.getId()); return ps.executeUpdate()>0;
        } catch(SQLException ex) { throw new DatabaseException("Profil pemain gagal diperbarui.",ex); }
    }
    /** Menghapus profil berdasarkan ID; riwayat skor terkait ikut dihapus oleh foreign key. */
    public boolean delete(int id) {
        String sql="DELETE FROM player_profiles WHERE id=?";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1,id); return ps.executeUpdate()>0;
        } catch(SQLException ex) { throw new DatabaseException("Profil pemain gagal dihapus.",ex); }
    }
}
