package com.reservacinema.report.service;

import com.reservacinema.common.exception.NotFoundException;
import com.reservacinema.payment.repository.PaymentRepository;
import com.reservacinema.reservation.entity.ReservationStatus;
import com.reservacinema.reservation.repository.ReservationRepository;
import com.reservacinema.reservation.repository.ReservationSeatRepository;
import com.reservacinema.report.dto.RevenueReport;
import com.reservacinema.report.dto.ShowtimeReport;
import com.reservacinema.room.repository.SeatRepository;
import com.reservacinema.showtime.entity.Showtime;
import com.reservacinema.showtime.repository.ShowtimeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationSeatRepository reservationSeatRepository;
    private final SeatRepository seatRepository;
    private final ShowtimeRepository showtimeRepository;

    public ReportServiceImpl(PaymentRepository paymentRepository,
                             ReservationRepository reservationRepository,
                             ReservationSeatRepository reservationSeatRepository,
                             SeatRepository seatRepository,
                             ShowtimeRepository showtimeRepository) {
        this.paymentRepository = paymentRepository;
        this.reservationRepository = reservationRepository;
        this.reservationSeatRepository = reservationSeatRepository;
        this.seatRepository = seatRepository;
        this.showtimeRepository = showtimeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public RevenueReport revenue(LocalDate from, LocalDate to) {
        // Datas padrão: últimos 30 dias, se não informadas.
        LocalDate end = to != null ? to : LocalDate.now(ZONE);
        LocalDate start = from != null ? from : end.minusDays(30);

        // Convertendo o intervalo de dias local para instantes UTC [início, fim+1 dia).
        Instant fromInstant = start.atStartOfDay(ZONE).toInstant();
        Instant toInstant = end.plusDays(1).atStartOfDay(ZONE).toInstant();

        BigDecimal total = paymentRepository.totalRevenue(fromInstant, toInstant);
        long count = paymentRepository.countApproved(fromInstant, toInstant);

        // Cada linha do agrupamento por filme vem como Object[]: [título, soma, quantidade].
        List<RevenueReport.MovieRevenue> byMovie = paymentRepository.revenueByMovie(fromInstant, toInstant).stream()
                .map(row -> new RevenueReport.MovieRevenue(
                        (String) row[0],
                        (BigDecimal) row[1],
                        ((Number) row[2]).longValue()))
                .toList();

        return new RevenueReport(start, end, total, count, byMovie);
    }

    @Override
    @Transactional(readOnly = true)
    public ShowtimeReport showtime(Long showtimeId) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new NotFoundException("Sessão " + showtimeId + " não encontrada"));

        int capacity = (int) seatRepository.countByRoomId(showtime.getRoom().getId());
        long sold = reservationSeatRepository.countByShowtimeIdAndActiveTrue(showtimeId);
        long available = capacity - sold;
        double occupancy = capacity == 0 ? 0.0 : (double) sold / capacity;

        // Reservas por status: transformamos a lista de [status, contagem] num mapa.
        Map<ReservationStatus, Long> byStatus = new EnumMap<>(ReservationStatus.class);
        for (Object[] row : reservationRepository.countByStatusForShowtime(showtimeId)) {
            byStatus.put((ReservationStatus) row[0], ((Number) row[1]).longValue());
        }

        BigDecimal revenue = paymentRepository.revenueByShowtime(showtimeId);

        return new ShowtimeReport(
                showtime.getId(),
                showtime.getMovie().getTitle(),
                showtime.getRoom().getName(),
                showtime.getStartsAt(),
                capacity, sold, available, occupancy,
                byStatus.getOrDefault(ReservationStatus.CONFIRMED, 0L),
                byStatus.getOrDefault(ReservationStatus.PENDING_PAYMENT, 0L),
                byStatus.getOrDefault(ReservationStatus.CANCELLED, 0L),
                revenue);
    }
}
