package main.java.model;

public class RiwayatPenjualan {

    private int id;
    private String tanggalWaktu;
    private String namaKasir;
    private String detail;
    private double total;

    public RiwayatPenjualan(
            int id,
            String tanggalWaktu,
            String namaKasir,
            String detail,
            double total) {

        this.id = id;
        this.tanggalWaktu = tanggalWaktu;
        this.namaKasir = namaKasir;
        this.detail = detail;
        this.total = total;
    }

    public int getId() {
        return id;
    }

    public String getTanggalWaktu() {
        return tanggalWaktu;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public String getDetail() {
        return detail;
    }

    public double getTotal() {
        return total;
    }
}