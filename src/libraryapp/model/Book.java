package libraryapp.model;

import java.io.Serializable;
import java.util.UUID;

public class Book implements Serializable {
    private String id;
    private String title;
    private String author;
    private boolean available;

    public Book(String title, String author) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.author = author;
        this.available = true;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isAvailable() { return available; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setAvailable(boolean available) { this.available = available; }
    @Override
    public String toString() { return title + " - " + author; }
}
