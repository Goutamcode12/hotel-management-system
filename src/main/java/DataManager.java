import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class DataManager {
    private static final String ROOMS_FILE = "rooms.txt";
    private static final String BOOKINGS_FILE = "bookings.txt";
    private static final String HISTORY_FILE = "history.txt";

    public static void saveRooms(List<Room> rooms) {
        try (PrintWriter out = new PrintWriter(new FileWriter(ROOMS_FILE))) {
            for (Room r : rooms) {
                out.println(r.getRoomNumber() + "," + r.getRoomType() + "," + r.getPricePerDay() + "," + r.isAvailable());
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static List<Room> loadRooms() {
        List<Room> list = new ArrayList<>();
        File file = new File(ROOMS_FILE);
        if (!file.exists()) return list;
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split(",");
                if (p.length == 4) {
                    Room r = new Room(Integer.parseInt(p[0]), p[1], Double.parseDouble(p[2]));
                    r.setAvailable(Boolean.parseBoolean(p[3]));
                    list.add(r);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public static void saveBookings(List<Customer> bookings) {
        saveCustomerList(bookings, BOOKINGS_FILE);
    }

    public static List<Customer> loadBookings() {
        return loadCustomerList(BOOKINGS_FILE);
    }

    public static void saveHistory(List<Customer> history) {
        saveCustomerList(history, HISTORY_FILE);
    }

    public static List<Customer> loadHistory() {
        return loadCustomerList(HISTORY_FILE);
    }

    private static void saveCustomerList(List<Customer> list, String filename) {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            for (Customer c : list) {
                String checkOutStr = c.getCheckoutDate() != null ? c.getCheckoutDate().toString() : "null";
                out.println(c.getCustomerName() + "|" + c.getContactNumber() + "|" + 
                            c.getRoomNumber() + "|" + c.getRoomType() + "|" + 
                            c.getPricePerDay() + "|" + c.getCheckInDate() + "|" + checkOutStr);
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static List<Customer> loadCustomerList(String filename) {
        List<Customer> list = new ArrayList<>();
        File file = new File(filename);
        if (!file.exists()) return list;
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 6) {
                    LocalDate in = LocalDate.parse(p[5]);
                    LocalDate out = (p.length > 6 && !p[6].equals("null")) ? LocalDate.parse(p[6]) : null;
                    list.add(new Customer(p[0], p[1], Integer.parseInt(p[2]), p[3], 
                                         Double.parseDouble(p[4]), in, out));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}
