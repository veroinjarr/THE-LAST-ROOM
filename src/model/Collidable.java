package model;

import java.awt.Rectangle;

/**
 * Kontrak bagi objek permainan yang dapat terlibat dalam pemeriksaan tabrakan.
 * Interface ini digunakan oleh karakter dan objek interaktif karena keduanya
 * memiliki area fisik di dalam ruangan permainan.
 *
 * Dibantu AI untuk merancang kontrak collision yang dapat digunakan bersama.
 */
public interface Collidable {

    /**
     * Mengambil area objek yang digunakan untuk pemeriksaan tabrakan.
     *
     * @return area objek
     */
    Rectangle getBounds();

    /**
     * Memeriksa apakah area objek berpotongan dengan area lain.
     *
     * @param other area pembanding
     * @return true jika kedua area berpotongan
     */
    default boolean intersects(Rectangle other) {
        return other != null && getBounds().intersects(other);
    }
}
