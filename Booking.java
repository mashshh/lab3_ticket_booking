import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Booking {
    private final int id;
    private final String userName;
    private final ArrayList<Seat> seats;
    private final long createdTime; // время создания в миллисекундах
    private BookingStatus status;

    public Booking(int id, String userName, ArrayList<Seat> seats) {
        this.id = id;
        this.userName = userName;
        this.seats = seats;
        this.createdTime = System.currentTimeMillis();
        this.status = BookingStatus.WAITING_PAYMENT;
    }

    public int getId() { return id; }
    public String getUserName() { return userName; }
    public long getCreatedTime() { return createdTime; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public List<Seat> getSeats() {
        return Collections.unmodifiableList(seats);
    }
}
