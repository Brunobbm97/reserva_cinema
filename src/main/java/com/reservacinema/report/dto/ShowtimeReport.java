package com.reservacinema.report.dto;

import java.math.BigDecimal;
import java.time.Instant;

/** Relatório de uma sessão: ocupação, reservas por status e receita. */
public record ShowtimeReport(
        Long showtimeId,
        String movieTitle,
        String roomName,
        Instant startsAt,
        int capacity,
        long seatsSold,
        long seatsAvailable,
        double occupancyRate,   // 0.0 a 1.0
        long confirmedReservations,
        long pendingReservations,
        long cancelledReservations,
        BigDecimal revenue) {
}
