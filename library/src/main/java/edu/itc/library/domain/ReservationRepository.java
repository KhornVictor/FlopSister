package edu.itc.library.domain;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository {

    Optional<Reservation> findById(Long reservationId);

    List<Reservation> findByBookIsbn(String isbn);

    Reservation save(Reservation reservation);
}
