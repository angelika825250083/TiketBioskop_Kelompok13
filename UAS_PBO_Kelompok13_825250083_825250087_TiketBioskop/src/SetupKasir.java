import main.java.database.KasirDAO;

public class SetupKasir {

    public static void main(String[] args) {

        try {

            KasirDAO dao = new KasirDAO();

            dao.tambahKasir("cika", "123");

            System.out.println(
                "Akun kasir berhasil dibuat."
            );

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }
}