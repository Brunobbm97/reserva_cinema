package com.reservacinema.report.service;

import com.reservacinema.report.dto.RevenueReport;
import com.reservacinema.report.dto.ShowtimeReport;

import java.time.LocalDate;

public interface ReportService {

    /** Receita entre duas datas (inclusive a inicial, exclusive o dia seguinte à final). */
    RevenueReport revenue(LocalDate from, LocalDate to);

    /** Ocupação, reservas e receita de uma sessão. */
    ShowtimeReport showtime(Long showtimeId);
}
