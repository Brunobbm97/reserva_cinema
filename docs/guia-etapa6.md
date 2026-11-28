# Guia da Etapa 6: relatórios do administrador

Última etapa do planejamento inicial. O admin agora tem dois relatórios: **receita** (quanto
foi arrecadado, no total e por filme) e **ocupação de uma sessão** (quão cheia está e quanto
rendeu).

---

## Parte A: atualizar e rodar

1. `git pull` e **Reload All Maven Projects**.
2. Rode a aplicação. Não há migração nova: os relatórios só leem as tabelas que já existem.

---

## Parte B: a ideia

Os relatórios somam e contam muitas linhas. Em vez de trazer tudo para o Java e somar aqui,
pedimos ao **banco** já os totais, com `SUM`, `COUNT` e `GROUP BY`. O banco é feito para isso
e devolve só os números (decisão D29).

---

## Parte C: o que cada classe faz

| Classe | O que faz | Métodos que valem a atenção |
|---|---|---|
| `ReportController` | `GET /api/admin/reports/revenue` e `.../showtimes/{id}` (só ADMIN) | `revenue` aceita `?from=&to=` |
| `ReportService` / `ReportServiceImpl` | Monta os relatórios a partir das consultas | `revenue`: total + por filme; `showtime`: ocupação + reservas por status + receita |
| `RevenueReport` / `ShowtimeReport` | Os relatórios como a API devolve | — |

As consultas de agregação ficam nos repositórios já existentes:
- `PaymentRepository.totalRevenue`, `countApproved`, `revenueByMovie`, `revenueByShowtime`.
- `ReservationRepository.countByStatusForShowtime`.
- `ReservationSeatRepository.countByShowtimeIdAndActiveTrue` e `SeatRepository.countByRoomId`.

### Como a ocupação é calculada (decisão D30)

- **capacidade** = número de assentos da sala.
- **vendidos** = `reservation_seats` ativos da sessão (os mesmos do mapa da Etapa 3 e da trava
  de overbooking).
- **ocupação** = vendidos ÷ capacidade.
- **receita** da sessão = soma dos pagamentos **aprovados** das reservas dela.

Repare: uma reserva pendente conta como assento ocupado (ela segura o lugar), mas só entra na
receita depois de paga. Por isso o relatório pode mostrar "75% ocupado" com uma receita menor.

---

## Parte D: testar no Insomnia ou Postman (como admin)

Monte um cenário: crie filme, sala e sessão; com um usuário comum, faça duas reservas (pague
uma, deixe a outra pendente). Depois, com o token do admin:

**1. Relatório da sessão**
`GET /api/admin/reports/showtimes/{id}`
```json
{
  "capacity": 4,
  "seatsSold": 3,
  "seatsAvailable": 1,
  "occupancyRate": 0.75,
  "confirmedReservations": 1,
  "pendingReservations": 1,
  "cancelledReservations": 0,
  "revenue": 100.00
}
```

**2. Relatório de receita**
`GET /api/admin/reports/revenue?from=2026-11-01&to=2026-11-30` (sem datas = últimos 30 dias).
Traz o total, a quantidade de pagamentos aprovados e a receita por filme.

**3. Segurança:** com um token de usuário comum, qualquer `/api/admin/reports/**` dá `403`.
Sessão inexistente dá `404`.

---

## Parte E: ver no pgAdmin

Você pode conferir os mesmos números na mão. Receita por filme, por exemplo:
```sql
SELECT m.title, SUM(p.amount) AS receita, COUNT(*) AS pagamentos
FROM payments p
JOIN reservations r ON r.id = p.reservation_id
JOIN showtimes s ON s.id = r.showtime_id
JOIN movies m ON m.id = s.movie_id
WHERE p.status = 'APPROVED'
GROUP BY m.id, m.title
ORDER BY receita DESC;
```
É exatamente a consulta que o `PaymentRepository.revenueByMovie` faz.

---

## Resumo dos endpoints da Etapa 6

| Método | Rota | Acesso | O que faz |
|---|---|---|---|
| GET | `/api/admin/reports/revenue?from=&to=` | ADMIN | Receita total e por filme no período |
| GET | `/api/admin/reports/showtimes/{id}` | ADMIN | Ocupação, reservas por status e receita da sessão |
