package edu.itc.library.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reservationId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "book_isbn", nullable = false)
    private Book book;

    @ManyToOne(optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member holder;

    private LocalDate reservedOn;
    private int queuePosition;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    protected Reservation() {
        // Required by JPA
    }

    public Reservation(Book book, Member holder,
                       LocalDate reservedOn, int queuePosition) {

        this.book = book;
        this.holder = holder;
        this.reservedOn = reservedOn;
        this.queuePosition = queuePosition;
        this.status = ReservationStatus.WAITING;
    }
}