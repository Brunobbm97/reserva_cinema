package com.reservacinema.payment.repository;

import com.reservacinema.payment.entity.Payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByReservationIdOrderByCreatedAtDesc(Long reservationId);

    /** Receita total (soma dos pagamentos aprovados) num intervalo de tempo. */
    @Query("""
            select coalesce(sum(p.amount), 0) from Payment p
            where p.status = com.reservacinema.payment.entity.PaymentStatus.APPROVED
              and p.createdAt >= :from and p.createdAt < :to""")
    BigDecimal totalRevenue(@Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            select count(p) from Payment p
            where p.status = com.reservacinema.payment.entity.PaymentStatus.APPROVED
              and p.createdAt >= :from and p.createdAt < :to""")
    long countApproved(@Param("from") Instant from, @Param("to") Instant to);

    /** Receita aprovada agrupada por filme. Cada linha: [título, soma, quantidade]. */
    @Query("""
            select m.title, coalesce(sum(p.amount), 0), count(p)
            from Payment p
              join p.reservation r
              join r.showtime s
              join s.movie m
            where p.status = com.reservacinema.payment.entity.PaymentStatus.APPROVED
              and p.createdAt >= :from and p.createdAt < :to
            group by m.id, m.title
            order by sum(p.amount) desc""")
    List<Object[]> revenueByMovie(@Param("from") Instant from, @Param("to") Instant to);

    /** Receita aprovada dos pagamentos de uma sessão específica. */
    @Query("""
            select coalesce(sum(p.amount), 0) from Payment p
            where p.status = com.reservacinema.payment.entity.PaymentStatus.APPROVED
              and p.reservation.showtime.id = :showtimeId""")
    BigDecimal revenueByShowtime(@Param("showtimeId") Long showtimeId);
}
