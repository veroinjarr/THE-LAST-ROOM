package service;

import exception.InvalidCollisionAreaException;
import model.GameObject;
import java.awt.Rectangle;
import java.util.List;

/**
 * Layanan pencarian objek terdekat yang bekerja terhadap kelas induk
 * GameObject. Pemanggilan getBounds() akan menjalankan implementasi milik
 * kelas objek sebenarnya (polimorfisme), tanpa pemeriksaan instanceof.
 *
 * Bantuan AI: menyusun layanan pencarian objek berbasis polimorfisme.
 */
public class GameObjectCollisionService {

    /**
     * Mengembalikan objek pertama yang area batasnya berada dalam jarak interaksi.
     *
     * @param <T> tipe konkret objek yang tetap dipertahankan oleh generic
     * @param objects daftar objek permainan
     * @param referenceBounds area karakter sebagai pembanding
     * @param margin jarak tambahan dalam satuan piksel
     * @return objek terdekat pertama, atau null jika tidak ada
     * @throws InvalidCollisionAreaException jika area atau jarak tidak valid
     */
    public <T extends GameObject> T findFirstNear(
            List<T> objects, Rectangle referenceBounds, int margin) {
        if (objects == null || referenceBounds == null || margin < 0) {
            throw new InvalidCollisionAreaException(
                    "Area pemeriksaan objek tidak valid. Silakan mulai ulang permainan.");
        }

        for (T object : objects) {
            if (object == null || object.getBounds() == null) {
                continue;
            }
            Rectangle interactionArea = new Rectangle(object.getBounds());
            interactionArea.grow(margin, margin);
            if (interactionArea.intersects(referenceBounds)) {
                return object;
            }
        }
        return null;
    }
}
