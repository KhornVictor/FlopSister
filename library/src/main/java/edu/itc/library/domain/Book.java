package edu.itc.library.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Book {

    @Id
    private String isbn;

    @Column(nullable = false)
    private String title;

    @ElementCollection
    private List<String> authors = new ArrayList<>();

    private int publishedYear;

    @OneToMany(
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @JoinColumn(name = "book_isbn", nullable = false)
    private List<Copy> copies = new ArrayList<>();

    protected Book() {
        // Required by JPA
    }

    public Book(String isbn, String title) {
        this.isbn = isbn;
        this.title = title;
    }

    public Book(String isbn, String title,
                List<String> authors, int publishedYear) {
        this(isbn, title);
        this.authors = new ArrayList<>(authors);
        this.publishedYear = publishedYear;
    }

    public Copy addCopy(String barcode, String shelf) {
        Copy copy = new Copy(barcode, shelf);
        copies.add(copy);
        return copy;
    }

    public List<Copy> copies() {
        return List.copyOf(copies);
    }

    public String isbn() {
        return isbn;
    }

    public String title() {
        return title;
    }
}