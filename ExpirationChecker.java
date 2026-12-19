public class ExpirationChecker extends Thread {
    private final BookingSystem system;

    private volatile boolean running = true;

    public ExpirationChecker(BookingSystem system) {
        this.system = system;
    }

    public void stopChecking() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            system.cancelExpired();
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
