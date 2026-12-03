package main.java.model;

public class Film {

    private int id;
    private String judulFilm;
    private String studio;
    private double harga;

    public Film(int id, String judulFilm, String studio, double harga) {
        this.id = id;
        this.judulFilm = judulFilm;
        this.studio = studio;
        this.harga = harga;
    }

    public int getId() {
        return id;
    }

    public String getJudulFilm() {
        return judulFilm;
    }

    public String getStudio() {
        return studio;
    }

    public double getHarga() {
        return harga;
    }

    @Override
    public String toString() {
        return judulFilm;
    }
}