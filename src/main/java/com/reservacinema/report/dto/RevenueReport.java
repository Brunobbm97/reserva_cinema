package com.reservacinema.report.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Relatório de receita (pagamentos aprovados) em um período. */
public record RevenueReport(
        LocalDate from,
        LocalDate to,
        BigDecimal totalRevenue,
        long approvedPayments,
        List<MovieRevenue> byMovie) {

    public record MovieRevenue(String movieTitle, BigDecimal revenue, long payments) {
    }
}
