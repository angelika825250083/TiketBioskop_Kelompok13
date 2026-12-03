package main.java.model;

public class Kasir implements Login {

    private int id;
    private String username;
    private String password;

    public Kasir(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public void SignIn() {
        System.out.println("Login berhasil.");
    }
}