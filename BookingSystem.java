import java.util.ArrayList;


public class BookingSystem {
    private final Seat[][] hall;
    private final ArrayList<Booking> bookings;
    private final ArrayList<Booking> pending;
    private final long reserveTimeMs;
    private int nextBookingId = 1;

    // статистика
    private int successfulBookings = 0;
    private int invalidRequests = 0;
    private int seatsTakenFailures = 0;
    private int paidBookings = 0;
    private int expiredBookings = 0;
    private int failedPayments = 0;

    public BookingSystem(int rows, int seatsInRow, long reserveTimeMs) {
        this.reserveTimeMs = reserveTimeMs;
        this.bookings = new ArrayList<Booking>();
        this.pending = new ArrayList<Booking>();
        this.hall = new Seat[rows][seatsInRow];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < seatsInRow; j++) {
                hall[i][j] = new Seat(i + 1, j + 1);
            }
        }
    }

    public synchronized Booking reserve(String userName, int row, int firstSeat, int count) {
        if (row < 1 || row > hall.length || firstSeat < 1 || count < 1
                || firstSeat + count - 1 > hall[0].length) {
            invalidRequests++;
            return null;
        }

        for (int i = 0; i < count; i++) {
            Seat seat = hall[row - 1][firstSeat - 1 + i];
            if (seat.getStatus() != SeatStatus.FREE) {
                seatsTakenFailures++;
                return null;
            }
        }

        ArrayList<Seat> chosen = new ArrayList<Seat>();
        int id = nextBookingId;
        nextBookingId++;
        for (int i = 0; i < count; i++) {
            Seat seat = hall[row - 1][firstSeat - 1 + i];
            seat.setStatus(SeatStatus.RESERVED);
            seat.setBookingId(id);
            chosen.add(seat);
        }
        Booking booking = new Booking(id, userName, chosen);
        bookings.add(booking);
        pending.add(booking);
        successfulBookings++;
        return booking;
    }

    public synchronized boolean pay(Booking booking) {
        if (booking.getStatus() != BookingStatus.WAITING_PAYMENT) {
            failedPayments++;
            return false;
        }

        if (System.currentTimeMillis() - booking.getCreatedTime() > reserveTimeMs) {
            expire(booking);
            failedPayments++;
            return false;
        }

        booking.setStatus(BookingStatus.PAID);
        for (Seat seat : booking.getSeats()) {
            seat.setStatus(SeatStatus.SOLD);
        }
        pending.remove(booking);
        paidBookings++;
        return true;
    }


    private void expire(Booking booking) {
        booking.setStatus(BookingStatus.EXPIRED);
        for (Seat seat : booking.getSeats()) {
            seat.setStatus(SeatStatus.FREE);
            seat.setBookingId(0);
        }
        pending.remove(booking);
        expiredBookings++;
        System.out.println("  [Авто-отмена] бронь №" + booking.getId()
                + " пользователя " + booking.getUserName() + " не оплачена вовремя");
    }

    public synchronized void cancelExpired() {
        long now = System.currentTimeMillis();
        for (int i = pending.size() - 1; i >= 0; i--) {
            Booking booking = pending.get(i);
            if (now - booking.getCreatedTime() > reserveTimeMs) {
                expire(booking);
            }
        }
    }

    public synchronized boolean hasPendingBookings() {
        return !pending.isEmpty();
    }

    public synchronized boolean checkConsistency() {
        int soldSeats = 0;
        for (int i = 0; i < hall.length; i++) {
            for (int j = 0; j < hall[i].length; j++) {
                if (hall[i][j].getStatus() == SeatStatus.SOLD) {
                    soldSeats++;
                }
            }
        }

        int seatsInPaidBookings = 0;
        for (Booking booking : bookings) {
            if (booking.getStatus() == BookingStatus.PAID) {
                for (Seat seat : booking.getSeats()) {
                    seatsInPaidBookings++;
                    if (seat.getStatus() != SeatStatus.SOLD || seat.getBookingId() != booking.getId()) {
                        return false;
                    }
                }
            }
        }
        return soldSeats == seatsInPaidBookings;
    }

    public synchronized void printHall() {
        System.out.println("Зал (. свободно, R бронь, X продано):");
        for (int i = 0; i < hall.length; i++) {
            System.out.print("Ряд " + (i + 1) + ": ");
            for (int j = 0; j < hall[i].length; j++) {
                SeatStatus status = hall[i][j].getStatus();
                if (status == SeatStatus.FREE) {
                    System.out.print(". ");
                } else if (status == SeatStatus.RESERVED) {
                    System.out.print("R ");
                } else {
                    System.out.print("X ");
                }
            }
            System.out.println();
        }
    }

    public synchronized void printStatistics() {
        System.out.println("=== Статистика ===");
        System.out.println("Успешных бронирований: " + successfulBookings);
        System.out.println("Неуспешных бронирований: " + (invalidRequests + seatsTakenFailures));
        System.out.println("   из них неверный запрос: " + invalidRequests);
        System.out.println("   из них места уже заняты: " + seatsTakenFailures);
        System.out.println("Оплачено броней: " + paidBookings);
        System.out.println("Отменено по таймеру: " + expiredBookings);
        System.out.println("Неудачных оплат (бронь уже отменена): " + failedPayments);
    }
}
