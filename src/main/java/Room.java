import javafx.beans.property.*;

public class Room {
    private final IntegerProperty roomNumber;
    private final StringProperty roomType;
    private final DoubleProperty pricePerDay;
    private final BooleanProperty available;

    public Room(int roomNumber, String roomType, double pricePerDay) {
        this.roomNumber = new SimpleIntegerProperty(roomNumber);
        this.roomType = new SimpleStringProperty(roomType);
        this.pricePerDay = new SimpleDoubleProperty(pricePerDay);
        this.available = new SimpleBooleanProperty(true);
    }

    // Property accessors (needed by PropertyValueFactory)
    public IntegerProperty roomNumberProperty() { return roomNumber; }
    public StringProperty roomTypeProperty() { return roomType; }
    public DoubleProperty pricePerDayProperty() { return pricePerDay; }
    public BooleanProperty availableProperty() { return available; }

    // Standard getters
    public int getRoomNumber() { return roomNumber.get(); }
    public String getRoomType() { return roomType.get(); }
    public double getPricePerDay() { return pricePerDay.get(); }
    public boolean isAvailable() { return available.get(); }

    // Setter
    public void setAvailable(boolean value) { available.set(value); }
}
