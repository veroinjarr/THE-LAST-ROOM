package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import exception.InvalidObjectKeyException;
import exception.InvalidGameObjectException;

/**
 * Koleksi objek permainan bertipe generik.
 * Map menjaga identitas objek berdasarkan kunci, sedangkan List dipakai
 * sebagai bentuk koleksi berurutan yang aman untuk diproses oleh game.
 *
 * Dibantu AI untuk membuat pengelolaan koleksi objek permainan yang generik.
 *
 * @param <T> jenis objek yang merupakan turunan GameObject
 */
public class GameObjectCollection<T extends GameObject> {

    private final Map<String, T> objects = new LinkedHashMap<>();

    /** Menambahkan atau memperbarui objek berdasarkan kunci unik.
     * @param key kunci objek
     * @param object objek permainan
     * @return objek sebelumnya jika kunci sudah digunakan, atau null
     */
    public T put(String key, T object) {
        if (key == null || key.trim().isEmpty()) {
            throw new InvalidObjectKeyException("Nama atau kunci objek tidak boleh kosong.");
        }
        if (object == null) {
            throw new InvalidGameObjectException("Objek permainan tidak boleh kosong.");
        }
        return objects.put(key, object);
    }

    /** Mengambil objek berdasarkan kunci.
     * @param key kunci objek
     * @return objek atau null jika tidak ditemukan
     */
    public T get(String key) {
        return objects.get(key);
    }

    /** Menghasilkan daftar objek sesuai urutan pendaftaran.
     * @return daftar objek yang tidak dapat dimodifikasi
     */
    public List<T> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(objects.values()));
    }

    /** Menghasilkan salinan daftar yang diurutkan dengan Comparator.
     * @param comparator aturan pengurutan
     * @return daftar terurut yang tidak dapat dimodifikasi
     */
    public List<T> sorted(Comparator<? super T> comparator) {
        List<T> result = new ArrayList<>(objects.values());
        result.sort(Objects.requireNonNull(comparator, "Comparator tidak boleh null."));
        return Collections.unmodifiableList(result);
    }

    /** Menyaring objek berdasarkan kondisi yang diberikan.
     * @param condition kondisi penyaringan
     * @return daftar objek yang memenuhi kondisi
     */
    public List<T> filter(Predicate<? super T> condition) {
        List<T> result = new ArrayList<>();
        for (T object : objects.values()) {
            if (condition.test(object)) {
                result.add(object);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /** Menghapus objek berdasarkan kunci.
     * @param key kunci objek
     * @return true jika objek berhasil dihapus
     */
    public boolean remove(String key) {
        return objects.remove(key) != null;
    }

    /** Mengembalikan jumlah objek.
     * @return jumlah objek tersimpan
     */
    public int size() {
        return objects.size();
    }

    /** Memeriksa apakah koleksi kosong.
     * @return true jika kosong
     */
    public boolean isEmpty() {
        return objects.isEmpty();
    }
}
