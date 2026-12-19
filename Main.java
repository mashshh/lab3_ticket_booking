import java.util.ArrayList;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("      СЦЕНАРИЙ 1: 15 пользователей, случайные места      ");
        runRandomScenario();

        System.out.println();
        System.out.println("      СЦЕНАРИЙ 2: 15 пользователей хотят ОДНО И ТО ЖЕ место      ");
        runSameSeatScenario();
    }

    private static void runRandomScenario() throws InterruptedException {

        BookingSystem system = new BookingSystem(5, 8, 2000);
        ExpirationChecker checker = new ExpirationChecker(system);
        checker.start();

        ArrayList<User> users = new ArrayList<User>();
        for (int i = 1; i <= 15; i++) {
            users.add(new User("Пользователь" + i, system));
        }
        runAndWait(users, system, checker);

        System.out.println();
        system.printHall();
        System.out.println();
        system.printStatistics();
        System.out.println("Проверка (проданные места = места в оплаченных бронях): "
                + (system.checkConsistency() ? "OK" : "ОШИБКА!"));
    }

    private static void runSameSeatScenario() throws InterruptedException {
        BookingSystem system = new BookingSystem(5, 8, 2000);
        ExpirationChecker checker = new ExpirationChecker(system);
        checker.start();

        ArrayList<User> users = new ArrayList<User>();
        for (int i = 1; i <= 15; i++) {
            users.add(new User("Пользователь" + i, system, 2, 3, 1));
        }
        runAndWait(users, system, checker);

        System.out.println();
        system.printHall();
        System.out.println();
        system.printStatistics();
        System.out.println("Проверка (проданные места = места в оплаченных бронях): "
                + (system.checkConsistency() ? "OK" : "ОШИБКА!"));
        System.out.println("Ожидаем: успешных бронирований ровно 1, неуспешных 14.");
    }

    private static void runAndWait(ArrayList<User> users, BookingSystem system,
                                   ExpirationChecker checker) throws InterruptedException {
        for (User user : users) {
            user.start();
        }
        for (User user : users) {
            user.join();
        }

        while (system.hasPendingBookings()) {
            Thread.sleep(100);
        }
        checker.stopChecking();
        checker.join();
    }
}
