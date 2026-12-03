package main.java.model;

import java.util.ArrayList;

public class Bundling extends Item {

    private ArrayList<Item> daftarItem;

    public Bundling(int id, String nama, double harga) {
        super(id, nama, harga);

        daftarItem = new ArrayList<Item>();
    }

    public ArrayList<Item> getDaftarItem() {
        return daftarItem;
    }

    public void addItem(Item item) {
        daftarItem.add(item);
    }

    @Override
    public double hitungHarga() {
        return getHarga();
    }

@Override
public String toString() {
    return getNama();
}

}