package com.reservacinema.report.controller;

import com.reservacinema.report.dto.RevenueReport;
import com.reservacinema.report.dto.ShowtimeReport;
import com.reservacinema.report.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Relatórios do administrador. Tudo sob /api/admin/**, então só ADMIN acessa
 * (regra do SecurityConfig).
 */
@RestController
@RequestMapping("/api/admin/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /** Receita de um período. Ex.: /api/admin/reports/revenue?from=2026-11-01&to=2026-11-30 */
    @GetMapping("/revenue")
    public RevenueReport revenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.revenue(from, to);
    }

    /** Ocupação, reservas por status e receita de uma sessão. */
    @GetMapping("/showtimes/{id}")
    public ShowtimeReport showtime(@PathVariable Long id) {
        return reportService.showtime(id);
    }
}
