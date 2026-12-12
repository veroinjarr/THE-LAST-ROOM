package model;

import java.time.LocalDateTime;

/** Satu slot penyimpanan progress permainan. */
public class SaveSlot {
    private final int id;
    private final String slotName;
    private final String roomName;
    private final LocalDateTime savedAt;
    private final String stateData;

    public SaveSlot(int id, String slotName, String roomName,
                    LocalDateTime savedAt, String stateData) {
        this.id = id;
        this.slotName = slotName;
        this.roomName = roomName;
        this.savedAt = savedAt;
        this.stateData = stateData;
    }
    public int getId() { return id; }
    public String getSlotName() { return slotName; }
    public String getRoomName() { return roomName; }
    public LocalDateTime getSavedAt() { return savedAt; }
    public String getStateData() { return stateData; }
    @Override public String toString() {
        return slotName + "  |  " + roomName + "  |  " + savedAt.toString().replace('T', ' ');
    }
}
