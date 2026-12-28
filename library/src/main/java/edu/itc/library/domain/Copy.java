package edu.itc.library.domain;

import jakarta.persistence.*;

@Entity
public class Copy {

    @Id
    private String barcode;

    @Column(nullable = false)
    private String shelf;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CopyStatus status;

    protected Copy() {
        // Required by JPA
    }

    Copy(String barcode, String shelf) {
        this.barcode = barcode;
        this.shelf = shelf;
        this.status = CopyStatus.AVAILABLE;
    }

    public String barcode() {
        return barcode;
    }

    public String shelf() {
        return shelf;
    }

    public CopyStatus status() {
        return status;
    }

    public void markOnLoan() {
        this.status = CopyStatus.ON_LOAN;
    }

    public void markAvailable() {
        this.status = CopyStatus.AVAILABLE;
    }

    public void markLost() {
        this.status = CopyStatus.LOST;
    }
}