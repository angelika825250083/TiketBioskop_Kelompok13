package main.java.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class JadwalTayang {

    private int id;
    private Film film;
    private LocalTime jamTayang;

    public JadwalTayang(int id, Film film, LocalTime jamTayang) {
        this.id = id;
        this.film = film;
        this.jamTayang = jamTayang;
    }

    public int getId() {
        return id;
    }

    public Film getFilm() {
        return film;
    }

    public LocalTime getJamTayang() {
        return jamTayang;
    }

    @Override
    public String toString() {
        return jamTayang.format(
            DateTimeFormatter.ofPattern("HH:mm")
        );
    }
}