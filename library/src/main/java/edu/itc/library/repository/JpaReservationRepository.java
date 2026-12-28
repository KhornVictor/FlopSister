package edu.itc.library.repository;

import edu.itc.library.domain.Reservation;
import edu.itc.library.domain.ReservationRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaReservationRepository
        extends JpaRepository<Reservation, Long>, ReservationRepository {

    @Override
    @Query("""
        SELECT r FROM Reservation r
        WHERE r.book.isbn = :isbn
        ORDER BY r.queuePosition ASC
        """)
    List<Reservation> findByBookIsbn(@Param("isbn") String isbn);
}
