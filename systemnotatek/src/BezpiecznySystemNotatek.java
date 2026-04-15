import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Scanner;

public class BezpiecznySystemNotatek {

    static HashMap<String, String> uzytkownicy = new HashMap<>();
    static HashMap<String, ArrayList<String>> notatki = new HashMap<>();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n    MENU");
            System.out.println("1. Rejestracja");
            System.out.println("2. Logowanie");
            System.out.println("3. Wyjdź");
            System.out.print("Wybór: ");
            String wybor = scanner.nextLine();

            if (wybor.equals("1")) {
                rejestracja();
            } else if (wybor.equals("2")) {
                logowanie();
            } else if (wybor.equals("3")) {
                break;
            }
        }
    }

    static void rejestracja() {
        System.out.print("Login: ");
        String login = scanner.nextLine();
        System.out.print("Hasło: ");
        String haslo = scanner.nextLine();

        if (uzytkownicy.containsKey(login)) {
            System.out.println("Taki użytkownik już istnieje");
            return;
        }

        try {
            String zahaszowane = sha256(haslo);
            uzytkownicy.put(login, zahaszowane);
            notatki.put(login, new ArrayList<>());
            System.out.println("Zarejestrowano");
        } catch (Exception e) {
            System.out.println("Błąd: " + e.getMessage());
        }
    }

    static void logowanie() {
        System.out.print("Login: ");
        String login = scanner.nextLine();
        System.out.print("Hasło: ");
        String haslo = scanner.nextLine();

        try {
            if (!uzytkownicy.containsKey(login)) {
                System.out.println("Nie ma takiego użytkownika");
                return;
            }

            String zahaszowane = sha256(haslo);
            if (!uzytkownicy.get(login).equals(zahaszowane)) {
                System.out.println("Złe hasło");
                return;
            }

            System.out.println("Zalogowano jako: " + login);
            menuUzytkownika(login);

        } catch (Exception e) {
            System.out.println("Błąd: " + e.getMessage());
        }
    }

    static void menuUzytkownika(String login) {
        while (true) {
            System.out.println("\n    MENU UŻYTKOWNIKA");
            System.out.println("1. Dodaj notatkę");
            System.out.println("2. Wyświetl notatki");
            System.out.println("3. Szukaj w notatkach");
            System.out.println("4. Wyloguj");
            System.out.print("Wybór: ");
            String wybor = scanner.nextLine();

            if (wybor.equals("1")) {
                dodajNotatke(login);
            } else if (wybor.equals("2")) {
                wyswietlNotatki(login);
            } else if (wybor.equals("3")) {
                szukajWNotatkach(login);
            } else if (wybor.equals("4")) {
                break;
            }
        }
    }

    static void dodajNotatke(String login) {
        System.out.print("Treść notatki: ");
        String tresc = scanner.nextLine();

        try {
            String zaszyfrowana = encrypt(tresc, login);
            notatki.get(login).add(zaszyfrowana);
            System.out.println("Notatka zapisana");
        } catch (Exception e) {
            System.out.println("Błąd szyfrowania: " + e.getMessage());
        }
    }

    static void wyswietlNotatki(String login) {
        ArrayList<String> lista = notatki.get(login);

        if (lista.isEmpty()) {
            System.out.println("Brak notatek.");
            return;
        }

        System.out.println("    TWOJE NOTATKI");
        for (int i = 0; i < lista.size(); i++) {
            try {
                String odszyfrowana = decrypt(lista.get(i), login);
                System.out.println((i + 1) + ". " + odszyfrowana);
            } catch (Exception e) {
                System.out.println((i + 1) + ". [błąd odczytu]");
            }
        }
    }

    static void szukajWNotatkach(String login) {
        System.out.print("Szukana fraza: ");
        String fraza = scanner.nextLine().toLowerCase();

        ArrayList<String> lista = notatki.get(login);
        int znalezione = 0;

        System.out.println("    WYNIKI WYSZUKIWANIA");
        for (int i = 0; i < lista.size(); i++) {
            try {
                String odszyfrowana = decrypt(lista.get(i), login);
                if (odszyfrowana.toLowerCase().contains(fraza)) {
                    System.out.println((i + 1) + ". " + odszyfrowana);
                    znalezione++;
                }
            } catch (Exception e) {
                System.out.println("Błąd odczytu notatki " + (i + 1));
            }
        }

        System.out.println("Znaleziono: " + znalezione);
    }

    static String sha256(String text) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(text.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    static String getKey(String login) {
        return (login + "0000000000000000").substring(0, 16);
    }

    static String encrypt(String data, String login) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(getKey(login).getBytes(), "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encrypted = cipher.doFinal(data.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }

    static String decrypt(String data, String login) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(getKey(login).getBytes(), "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decoded = Base64.getDecoder().decode(data);
        byte[] decrypted = cipher.doFinal(decoded);
        return new String(decrypted);
    }
}