import java.util.Random;


public class User extends Thread {
    private final String name;
    private final BookingSystem system;
    private final Random random = new Random();
    private final int row;
    private final int firstSeat;
    private final int count;
    private final int maxThinkTimeMs;

    public User(String name, BookingSystem system) {
        this.name = name;
        this.system = system;
        this.row = random.nextInt(5) + 1;
        this.firstSeat = random.nextInt(8) + 1;
        this.count = random.nextInt(3) + 1;
        this.maxThinkTimeMs = 3000;
    }

    public User(String name, BookingSystem system, int row, int firstSeat, int count) {
        this.name = name;
        this.system = system;
        this.row = row;
        this.firstSeat = firstSeat;
        this.count = count;
        this.maxThinkTimeMs = 500;
    }

    @Override
    public void run() {
        Booking booking = system.reserve(name, row, firstSeat, count);
        if (booking == null) {
            System.out.println(name + ": не удалось забронировать " + count
                    + " мест в ряду " + row + " с места " + firstSeat);
            return;
        }
        System.out.println(name + ": забронировал " + count + " мест в ряду " + row
                + " с места " + firstSeat + " (бронь №" + booking.getId() + ")");

        try {
            Thread.sleep(random.nextInt(maxThinkTimeMs));
        } catch (InterruptedException e) {
            return;
        }

        if (system.pay(booking)) {
            System.out.println(name + ": оплатил бронь №" + booking.getId());
        } else {
            System.out.println(name + ": не успел оплатить бронь №" + booking.getId());
        }
    }
}
