package main.java.model;

import java.util.ArrayList;

public class Penjualan implements Cetak {

    private int id;
    private String tanggalWaktu;
    private Kasir kasir;
    private ArrayList<Item> listItem;

    public Penjualan(
            int id,
            String tanggalWaktu,
            Kasir kasir) {

        this.id = id;
        this.tanggalWaktu = tanggalWaktu;
        this.kasir = kasir;
        listItem = new ArrayList<Item>();
    }

    public int getId() {
        return id;
    }

    public String getTanggalWaktu() {
        return tanggalWaktu;
    }

    public Kasir getKasir() {
        return kasir;
    }

    public ArrayList<Item> getListItem() {
        return listItem;
    }

    public void addItem(Item item) {
        listItem.add(item);
    }

    public double hitungTotal() {

        double total = 0;

        for (Item item : listItem) {
            total += item.hitungHarga();
        }

        return total;
    }

    public ArrayList<Tiket> getSemuaTiket() {

        ArrayList<Tiket> daftarTiket =
            new ArrayList<Tiket>();

        for (Item item : listItem) {

            if (item instanceof Tiket) {

                daftarTiket.add((Tiket) item);

            } else if (item instanceof Bundling) {

                Bundling paket = (Bundling) item;

                for (Item isi : paket.getDaftarItem()) {

                    if (isi instanceof Tiket) {
                        daftarTiket.add((Tiket) isi);
                    }
                }
            }
        }

        return daftarTiket;
    }

    public ArrayList<Bundling> getSemuaBundling() {

        ArrayList<Bundling> daftarBundling =
            new ArrayList<Bundling>();

        for (Item item : listItem) {

            if (item instanceof Bundling) {
                daftarBundling.add((Bundling) item);
            }
        }

        return daftarBundling;
    }

    @Override
    public String getStrukTiket() {

        String hasil = "";

        for (Tiket tiket : getSemuaTiket()) {

            hasil += "================================\n";
            hasil += "          BIOSKOP III\n";
            hasil += "================================\n\n";

            hasil += tiket.getFilm().getJudulFilm() + "\n";
            hasil += "DATE   : " + tanggalWaktu + "\n";

            hasil += "TIME   : " +
                tiket.getJadwal().getJamTayang() + "\n";

            hasil += "STUDIO : " +
                tiket.getFilm().getStudio() + "\n";

            hasil += "SEAT   : " +
                tiket.getNoKursi() + "\n";

            hasil += "PRICE  : Rp" +
                (int) tiket.getHarga() + "\n\n";

            hasil += "TICKET ID : " + id + "\n";
            hasil += "          ENJOY THE MOVIE!\n";
            hasil += "================================\n\n";
        }

        return hasil;
    }

    @Override
    public String getStrukBundling() {

        String hasil = "";

        hasil += "================================\n";
        hasil += "          BIOSKOP III\n";
        hasil += "       BUNDLING RECEIPT\n";
        hasil += "================================\n";

        hasil += "SALE ID : " + id + "\n";
        hasil += "KASIR   : " + kasir.getUsername() + "\n";
        hasil += "DATE    : " + tanggalWaktu + "\n";

        hasil += "--------------------------------\n";

        for (Bundling paket : getSemuaBundling()) {

            hasil += paket.getNama() + "\n";

            for (Item isi : paket.getDaftarItem()) {

                if (!(isi instanceof Tiket)) {
                    hasil += "- " + isi.getNama() + "\n";
                }
            }

            hasil += "Harga : Rp" +
                (int) paket.hitungHarga() + "\n";
        }

        hasil += "--------------------------------\n";
        hasil += "TOTAL : Rp" +
            (int) hitungTotal() + "\n";

        hasil += "================================\n";
        hasil += "       TERIMA KASIH\n";
        hasil += "================================\n";

        return hasil;
    }
}