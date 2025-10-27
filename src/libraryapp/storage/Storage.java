package libraryapp.storage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Storage {
    private static final String MEMBER_FILE = "members.ser";
    private static final String BOOK_FILE = "books.ser";
    private static final String TX_FILE = "transactions.ser";

    @SuppressWarnings("unchecked")
    public static <T> List<T> load(String filename) {
        File f = new File(filename);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<T>) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static <T> void save(String filename, List<T> list) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static java.util.List<?> loadMembers() { return load(MEMBER_FILE); }
    public static java.util.List<?> loadBooks() { return load(BOOK_FILE); }
    public static java.util.List<?> loadTransactions() { return load(TX_FILE); }

    public static <T> void saveMembers(List<T> list) { save(MEMBER_FILE, list); }
    public static <T> void saveBooks(List<T> list) { save(BOOK_FILE, list); }
    public static <T> void saveTransactions(List<T> list) { save(TX_FILE, list); }
}
