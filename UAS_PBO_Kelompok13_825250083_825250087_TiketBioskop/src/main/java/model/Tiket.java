package main.java.model;

public class Tiket extends Item {

    private Film film;
    private JadwalTayang jadwal;
    private String noKursi;

    public Tiket(
        int id,
        Film film,
        JadwalTayang jadwal,
        String noKursi
    ) {
        super(id, "Tiket", film.getHarga());

        this.film = film;
        this.jadwal = jadwal;
        this.noKursi = noKursi;
    }

    public Film getFilm() {
        return film;
    }

    public JadwalTayang getJadwal() {
        return jadwal;
    }

    public String getNoKursi() {
        return noKursi;
    }

    @Override
    public double hitungHarga() {
        return getHarga();
    }
}