public class Seat {
    private final int row;
    private final int number;
    private SeatStatus status;
    private int bookingId;

    public Seat(int row, int number) {
        this.row = row;
        this.number = number;
        this.status = SeatStatus.FREE;
        this.bookingId = 0;
    }

    public int getRow() { return row; }
    public int getNumber() { return number; }
    public SeatStatus getStatus() { return status; }
    public int getBookingId() { return bookingId; }

    public void setStatus(SeatStatus status) { this.status = status; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
}
