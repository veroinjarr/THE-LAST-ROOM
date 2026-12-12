package model;

/** Data profil pemain yang disimpan di basis data. */
public class PlayerProfile {
    private int id;
    private String playerName;

    public PlayerProfile(int id, String playerName) {
        this.id = id;
        setPlayerName(playerName);
    }
    public PlayerProfile(String playerName) { this(0, playerName); }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) throw new IllegalArgumentException("Nama pemain wajib diisi.");
        if (playerName.trim().length() > 40) throw new IllegalArgumentException("Nama pemain maksimal 40 karakter.");
        this.playerName = playerName.trim();
    }
}
