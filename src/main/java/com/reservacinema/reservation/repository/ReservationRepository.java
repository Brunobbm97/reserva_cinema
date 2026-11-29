package com.reservacinema.reservation.repository;

import com.reservacinema.reservation.entity.Reservation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Reservation> findByIdAndUserId(Long id, Long userId);

    /** Conta reservas de uma sessão agrupadas por status. Cada linha: [status, quantidade]. */
    @Query("""
            select r.status, count(r) from Reservation r
            where r.showtime.id = :showtimeId
            group by r.status""")
    java.util.List<Object[]> countByStatusForShowtime(@Param("showtimeId") Long showtimeId);
}
