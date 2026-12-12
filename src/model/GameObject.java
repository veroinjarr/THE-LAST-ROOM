package model;

import java.awt.Rectangle;

/**
 * Kelas induk abstrak untuk objek yang menjadi bagian dari dunia permainan.
 * Setiap objek permainan wajib menyediakan batas area untuk kebutuhan
 * interaksi dan pemeriksaan tabrakan.
 *
 * Dibantu AI untuk menyusun abstraksi dasar objek permainan THE LAST ROOM.
 */
public abstract class GameObject {

    /**
     * Mengembalikan area objek di dalam dunia permainan.
     *
     * @return salinan atau representasi area objek
     */
    public abstract Rectangle getBounds();
}
