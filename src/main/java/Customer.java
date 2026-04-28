import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Customer {
    private final StringProperty customerName;
    private final StringProperty contactNumber;
    private final IntegerProperty roomNumber;
    private final StringProperty roomType;
    private final DoubleProperty pricePerDay;
    private final ObjectProperty<LocalDate> checkInDate;
    private final ObjectProperty<LocalDate> checkoutDate;

    public Customer(String name, String contact, int roomNum, String type, double price, LocalDate date) {
        this(name, contact, roomNum, type, price, date, null);
    }

    public Customer(String name, String contact, int roomNum, String type, double price, LocalDate checkIn, LocalDate checkout) {
        this.customerName = new SimpleStringProperty(name);
        this.contactNumber = new SimpleStringProperty(contact);
        this.roomNumber = new SimpleIntegerProperty(roomNum);
        this.roomType = new SimpleStringProperty(type);
        this.pricePerDay = new SimpleDoubleProperty(price);
        this.checkInDate = new SimpleObjectProperty<>(checkIn);
        this.checkoutDate = new SimpleObjectProperty<>(checkout);
    }

    public StringProperty customerNameProperty() { return customerName; }
    public StringProperty contactNumberProperty() { return contactNumber; }
    public IntegerProperty roomNumberProperty() { return roomNumber; }
    public StringProperty roomTypeProperty() { return roomType; }
    public DoubleProperty pricePerDayProperty() { return pricePerDay; }
    public ObjectProperty<LocalDate> checkInDateProperty() { return checkInDate; }
    public ObjectProperty<LocalDate> checkoutDateProperty() { return checkoutDate; }

    public String getCustomerName() { return customerName.get(); }
    public String getContactNumber() { return contactNumber.get(); }
    public int getRoomNumber() { return roomNumber.get(); }
    public String getRoomType() { return roomType.get(); }
    public double getPricePerDay() { return pricePerDay.get(); }
    public LocalDate getCheckInDate() { return checkInDate.get(); }
    public LocalDate getCheckoutDate() { return checkoutDate.get(); }
    public void setCheckoutDate(LocalDate date) { this.checkoutDate.set(date); }
    public void setCustomerName(String name) { this.customerName.set(name); }
    public void setContactNumber(String contact) { this.contactNumber.set(contact); }

    public double calculateTotalBill() {
        LocalDate end = getCheckoutDate() != null ? getCheckoutDate() : LocalDate.now();
        long days = ChronoUnit.DAYS.between(getCheckInDate(), end);
        if (days <= 0) days = 1; // Minimum 1 day charge
        return days * getPricePerDay();
    }
}
