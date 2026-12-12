
package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Inventory {

    private List<String> items;

    public Inventory() {
        items = new ArrayList<>();
    }

    // Menambahkan benda ke inventory
    public boolean addItem(String item) {

        if (item == null || item.trim().isEmpty()) {
            return false;
        }

        if (items.contains(item)) {
            return false;
        }

        items.add(item);
        return true;
    }

    // Memeriksa apakah benda tersedia
    public boolean hasItem(String item) {
        return items.contains(item);
    }

    // Menghapus benda dari inventory
    public boolean removeItem(String item) {
        return items.remove(item);
    }

    // Mendapatkan seluruh benda
    public List<String> getItems() {
        return Collections.unmodifiableList(
            new ArrayList<>(items)
        );
    }

    // Mendapatkan jumlah benda
    public int getItemCount() {
        return items.size();
    }

    // Memeriksa apakah inventory kosong
    public boolean isEmpty() {
        return items.isEmpty();
    }

    // Mengosongkan inventory
    public void clear() {
        items.clear();
    }
}
