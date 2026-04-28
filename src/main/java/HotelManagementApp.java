import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class HotelManagementApp extends Application {

    private final ObservableList<Room> rooms = FXCollections.observableArrayList();
    private final ObservableList<Customer> bookings = FXCollections.observableArrayList();
    private final ObservableList<Customer> history = FXCollections.observableArrayList();
    private StackPane contentArea;
    private VBox dashboardView, roomView, bookingView, checkoutView, searchView, updateView;
    private TableView<Room> roomTable;
    private TableView<Customer> bookingTable, checkoutTable;
    private PieChart occupancyChart;
    private Label occupancyRateLabel, activeBookingsLabel, todayRevenueLabel;
    private VBox roomCheckboxContainer;
    private ScrollPane roomScrollPane;
    private Button activeNavButton = null;

    private static final String BG = "#0f0f1a";
    private static final String SIDEBAR = "#16213e";
    private static final String CARD = "#1a1a2e";
    private static final String ACCENT = "#e94560";
    private static final String PURPLE = "#533483";
    private static final String TXT = "#ffffff";
    private static final String MUTED = "#8892b0";
    private static final String GREEN = "#00b894";
    private static final String FIELD = "#252545";

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:" + BG + ";");
        root.setTop(buildHeader());
        root.setLeft(buildSidebar());

        contentArea = new StackPane();
        contentArea.setPadding(new Insets(20));
        contentArea.setStyle("-fx-background-color:" + BG + ";");

        dashboardView = buildDashboardView();
        roomView = buildRoomView();
        bookingView = buildBookingView();
        checkoutView = buildCheckoutView();
        searchView = buildSearchView();
        updateView = buildUpdateView();
        contentArea.getChildren().addAll(dashboardView, roomView, bookingView, checkoutView, searchView, updateView);
        switchTo(dashboardView);
        root.setCenter(contentArea);

        loadData();

        Scene scene = new Scene(root, 1100, 750);
        String css = getClass().getResource("/style.css").toExternalForm();
        scene.getStylesheets().add(css);
        stage.setTitle("Hotel Management System");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    private HBox buildHeader() {
        HBox h = new HBox(8);
        h.setPadding(new Insets(15, 25, 15, 25));
        h.setAlignment(Pos.CENTER_LEFT);
        h.setStyle("-fx-background-color:linear-gradient(to right," + SIDEBAR + "," + PURPLE + ");");
        Label icon = new Label("\uD83C\uDFE8");
        icon.setStyle("-fx-font-size:28;");
        Label title = new Label("  Hotel Management System");
        title.setStyle("-fx-text-fill:" + TXT + ";-fx-font-size:22;-fx-font-weight:bold;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label dt = new Label("\uD83D\uDCC5 " + LocalDate.now());
        dt.setStyle("-fx-text-fill:" + MUTED + ";-fx-font-size:14;");
        h.getChildren().addAll(icon, title, sp, dt);
        return h;
    }

    private VBox buildSidebar() {
        VBox sb = new VBox(5);
        sb.setPadding(new Insets(20, 10, 20, 10));
        sb.setPrefWidth(210);
        sb.setStyle("-fx-background-color:" + SIDEBAR + ";");
        Label nav = new Label("NAVIGATION");
        nav.setStyle("-fx-text-fill:" + MUTED + ";-fx-font-size:11;-fx-font-weight:bold;");
        nav.setPadding(new Insets(0, 0, 10, 10));

        Button b0 = navBtn("Dashboard");
        Button b1 = navBtn("Room Management");
        Button b2 = navBtn("Bookings");
        Button b3 = navBtn("Checkout");
        Button b4 = navBtn("Search Guest");
        Button b5 = navBtn("Update Details");
        b0.setOnAction(e -> { switchTo(dashboardView); hilite(b0); updateDashboardStats(); });
        b1.setOnAction(e -> { switchTo(roomView); hilite(b1); });
        b2.setOnAction(e -> { switchTo(bookingView); hilite(b2); });
        b3.setOnAction(e -> { switchTo(checkoutView); hilite(b3); checkoutTable.refresh(); });
        b4.setOnAction(e -> { switchTo(searchView); hilite(b4); });
        b5.setOnAction(e -> { switchTo(updateView); hilite(b5); });
        hilite(b0);

        addDevTip(b0, "Concept: Navigation / Event Handling");
        addDevTip(b1, "Concept: CRUD / Room Management");
        addDevTip(b2, "Concept: Business Logic / Bookings");
        addDevTip(b3, "Concept: Multithreaded Checkout");
        addDevTip(b4, "Concept: Advanced Search Logic");
        addDevTip(b5, "Concept: Data Modification");

        sb.getChildren().addAll(nav, b0, b1, b2, b3, b4, b5);
        return sb;
    }

    private Button navBtn(String t) {
        Button b = new Button(t);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setPadding(new Insets(12, 15, 12, 15));
        b.setStyle(navStyle(false));
        b.setOnMouseEntered(e -> { if (b != activeNavButton) b.setStyle(navStyle(true)); });
        b.setOnMouseExited(e -> { if (b != activeNavButton) b.setStyle(navStyle(false)); });
        return b;
    }

    private String navStyle(boolean hover) {
        return "-fx-background-color:" + (hover ? CARD : "transparent") +
               ";-fx-text-fill:" + TXT + ";-fx-font-size:14;-fx-cursor:hand;-fx-background-radius:8;";
    }

    private void hilite(Button b) {
        if (activeNavButton != null) activeNavButton.setStyle(navStyle(false));
        activeNavButton = b;
        b.setStyle("-fx-background-color:" + ACCENT + ";-fx-text-fill:white;-fx-font-size:14;-fx-cursor:hand;-fx-background-radius:8;");
    }

    private void switchTo(VBox v) {
        for (var c : contentArea.getChildren()) { c.setVisible(false); c.setManaged(false); }
        v.setVisible(true);
        v.setManaged(true);
    }

    // ===== DASHBOARD VIEW =====
    private VBox buildDashboardView() {
        VBox v = new VBox(25);
        v.setPadding(new Insets(10));
        Label title = secTitle("Main Dashboard");

        HBox stats = new HBox(20);
        stats.getChildren().addAll(
            statCard("Occupancy Rate", occupancyRateLabel = new Label("0%"), PURPLE),
            statCard("Active Bookings", activeBookingsLabel = new Label("0"), GREEN)
        );

        VBox chartCard = card();
        chartCard.setPrefHeight(450);
        Label ct = cardTitle("Room Availability Distribution");
        occupancyChart = new PieChart();
        occupancyChart.setLegendVisible(true);
        occupancyChart.setLabelsVisible(true);
        chartCard.getChildren().addAll(ct, occupancyChart);

        addDevTip(occupancyChart, "Concept: Java Streams API (Filtering) - L174");
        addDevTip(occupancyRateLabel, "Concept: Dynamic UI Updating - L185");

        v.getChildren().addAll(title, stats, chartCard);
        return v;
    }

    private VBox statCard(String t, Label val, String col) {
        VBox c = card();
        c.setPrefWidth(250);
        c.setAlignment(Pos.CENTER);
        Label title = new Label(t);
        title.setStyle("-fx-text-fill:" + MUTED + ";-fx-font-size:14;");
        val.setStyle("-fx-text-fill:" + col + ";-fx-font-size:32;-fx-font-weight:bold;");
        c.getChildren().addAll(title, val);
        return c;
    }

    private void updateDashboardStats() {
        long available = rooms.stream().filter(Room::isAvailable).count();
        long occupied = rooms.size() - available;
        
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
            new PieChart.Data("Available", available),
            new PieChart.Data("Occupied", occupied)
        );
        occupancyChart.setData(pieData);
        
        if (rooms.size() > 0) {
            double rate = (double) occupied / rooms.size() * 100;
            occupancyRateLabel.setText(String.format("%.1f%%", rate));
        }
        if (activeBookingsLabel != null) {
            activeBookingsLabel.setText(String.valueOf(bookings.size()));
        }
    }

    private void updateTodayRevenue() {
        if (todayRevenueLabel == null) return;
        double todayTotal = history.stream()
            .filter(c -> c.getCheckoutDate() != null && c.getCheckoutDate().equals(LocalDate.now()))
            .mapToDouble(Customer::calculateTotalBill)
            .sum();
        todayRevenueLabel.setText(String.format("₹%.2f", todayTotal));
    }

    // ===== ROOM VIEW =====
    private VBox buildRoomView() {
        VBox v = new VBox(20);
        v.setPadding(new Insets(10));

        Label title = secTitle("Room Management");

        // Form
        VBox card = card();
        Label ft = cardTitle("Add New Room");
        GridPane g = new GridPane();
        g.setHgap(15); g.setVgap(12); g.setPadding(new Insets(15, 0, 0, 0));

        TextField numF = field("Room Number");
        ComboBox<String> typeC = new ComboBox<>();
        typeC.getItems().addAll("Single", "Double", "Deluxe");
        typeC.setPromptText("Select Type");
        styleCombo(typeC);
        TextField priceF = field("Price per Day");

        Button addB = actionBtn("Add Room", ACCENT);
        Button clrB = actionBtn("Clear", PURPLE);
        addDevTip(addB, "Concept: Data Persistence / File I/O - L291");

        g.add(lbl("Room Number:"), 0, 0); g.add(numF, 1, 0);
        g.add(lbl("Room Type:"), 2, 0);   g.add(typeC, 3, 0);
        g.add(lbl("Price/Day:"), 0, 1);   g.add(priceF, 1, 1);
        g.add(new HBox(10, addB, clrB), 2, 1, 2, 1);
        card.getChildren().addAll(ft, g);

        // Table
        VBox tc = card();
        VBox.setVgrow(tc, Priority.ALWAYS);
        HBox th = new HBox(10);
        th.setAlignment(Pos.CENTER_LEFT);
        Label tt = cardTitle("Room Directory");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button allB = smallBtn("Show All");
        Button avB = smallBtn("Available Only");
        th.getChildren().addAll(tt, sp, allB, avB);

        roomTable = new TableView<>();
        styleTable(roomTable);
        VBox.setVgrow(roomTable, Priority.ALWAYS);

        TableColumn<Room, Number> c1 = new TableColumn<>("Room No.");
        c1.setCellValueFactory(d -> d.getValue().roomNumberProperty());
        c1.setPrefWidth(100);

        TableColumn<Room, String> c2 = new TableColumn<>("Room Type");
        c2.setCellValueFactory(d -> d.getValue().roomTypeProperty());
        c2.setPrefWidth(150);

        TableColumn<Room, Number> c3 = new TableColumn<>("Price/Day");
        c3.setCellValueFactory(d -> d.getValue().pricePerDayProperty());
        c3.setPrefWidth(150);

        TableColumn<Room, String> c4 = new TableColumn<>("Status");
        c4.setPrefWidth(150);
        c4.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isAvailable() ? "Available" : "Occupied"));
        c4.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else {
                    setText(item);
                    setStyle("-fx-text-fill:" + (item.equals("Available") ? GREEN : ACCENT) + ";-fx-font-weight:bold;");
                }
            }
        });

        roomTable.getColumns().addAll(c1, c2, c3, c4);
        roomTable.setItems(rooms);
        tc.getChildren().addAll(th, roomTable);
        v.getChildren().addAll(title, card, tc);

        // Events
        addB.setOnAction(e -> {
            String rs = numF.getText().trim();
            String ps = priceF.getText().trim();
            if (rs.isEmpty() || ps.isEmpty()) { warn("All fields are mandatory."); return; }
            if (!rs.matches("\\d+")) { err("Room Number must be numeric."); return; }
            if (!ps.matches("\\d+(\\.\\d+)?")) { err("Price must be a valid number."); return; }

            try {
                int rn = Integer.parseInt(rs);
                String rt = typeC.getValue();
                double pr = Double.parseDouble(ps);
                if (rt == null) { warn("Please select a room type."); return; }
                for (Room r : rooms) if (r.getRoomNumber() == rn) { warn("Room " + rn + " already exists!"); return; }
                rooms.add(new Room(rn, rt, pr));
                DataManager.saveRooms(rooms);
                refreshRoomList();
                numF.clear(); priceF.clear(); typeC.setValue(null);
                info("Room " + rn + " added successfully!");
            } catch (NumberFormatException ex) { err("Enter valid numeric values."); }
        });
        clrB.setOnAction(e -> { numF.clear(); priceF.clear(); typeC.setValue(null); });
        allB.setOnAction(e -> { roomTable.setItems(rooms); });
        avB.setOnAction(e -> { roomTable.setItems(new FilteredList<>(rooms, r -> r.isAvailable())); });

        return v;
    }

    // ===== BOOKING VIEW =====
    private VBox buildBookingView() {
        VBox v = new VBox(20);
        v.setPadding(new Insets(10));

        Label title = secTitle("Customer Booking");

        VBox card = card();
        Label ft = cardTitle("Book a Room");
        GridPane g = new GridPane();
        g.setHgap(15); g.setVgap(12); g.setPadding(new Insets(15, 0, 0, 0));

        VBox formCol = new VBox(15);
        formCol.setPrefWidth(400);

        TextField nameF = field("Customer Name");
        TextField contF = field("Contact Number");
        DatePicker dateP = new DatePicker(LocalDate.now());
        dateP.setPrefWidth(Double.MAX_VALUE);
        dateP.setStyle("-fx-background-color:" + FIELD + ";-fx-text-fill:white;");
        
        formCol.getChildren().addAll(
            lbl("Customer Name"), nameF,
            lbl("Contact Number"), contF,
            lbl("Check-in Date"), dateP
        );

        VBox roomCol = new VBox(10);
        HBox.setHgrow(roomCol, Priority.ALWAYS);
        Label roomLabel = cardTitle("Select Room(s)");
        
        roomCheckboxContainer = new VBox(8);
        roomCheckboxContainer.setPadding(new Insets(10));
        roomCheckboxContainer.setStyle("-fx-background-color: transparent;");

        roomScrollPane = new ScrollPane(roomCheckboxContainer);
        roomScrollPane.setFitToWidth(true);
        roomScrollPane.setPrefHeight(200);
        roomScrollPane.setStyle("-fx-background:" + FIELD + "; -fx-background-color:" + FIELD + "; -fx-background-radius:8; -fx-border-color:" + PURPLE + "; -fx-border-radius:8; -fx-padding:2;");
        
        roomCol.getChildren().addAll(roomLabel, roomScrollPane);

        HBox mainLayout = new HBox(30, formCol, roomCol);
        mainLayout.setPadding(new Insets(15, 0, 0, 0));

        Button bookB = actionBtn("Complete Booking Procedure", ACCENT);
        bookB.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(bookB, new Insets(20, 0, 0, 0));

        card.getChildren().addAll(ft, mainLayout, bookB);

        VBox tc = card();
        VBox.setVgrow(tc, Priority.ALWAYS);
        Label tt = cardTitle("Active Bookings");

        bookingTable = new TableView<>();
        styleTable(bookingTable);
        VBox.setVgrow(bookingTable, Priority.ALWAYS);

        TableColumn<Customer, String> n = new TableColumn<>("Customer"); n.setCellValueFactory(new PropertyValueFactory<>("customerName")); n.setPrefWidth(150);
        TableColumn<Customer, String> cn = new TableColumn<>("Contact"); cn.setCellValueFactory(new PropertyValueFactory<>("contactNumber")); cn.setPrefWidth(120);
        TableColumn<Customer, Number> rn = new TableColumn<>("Room No."); rn.setCellValueFactory(d -> d.getValue().roomNumberProperty()); rn.setPrefWidth(80);
        TableColumn<Customer, String> rt = new TableColumn<>("Type"); rt.setCellValueFactory(new PropertyValueFactory<>("roomType")); rt.setPrefWidth(100);
        TableColumn<Customer, Number> pr = new TableColumn<>("Price/Day"); pr.setCellValueFactory(d -> d.getValue().pricePerDayProperty()); pr.setPrefWidth(100);
        TableColumn<Customer, String> dt = new TableColumn<>("Date"); dt.setCellValueFactory(new PropertyValueFactory<>("bookingDate")); dt.setPrefWidth(120);

        bookingTable.getColumns().addAll(n, cn, rn, rt, pr, dt);
        bookingTable.setItems(bookings);
        tc.getChildren().addAll(tt, bookingTable);
        v.getChildren().addAll(title, card, tc);

        bookB.setOnAction(e -> {
            String nm = nameF.getText().trim();
            String ct = contF.getText().trim();
            List<Room> selectedRooms = new ArrayList<>();
            for (var node : roomCheckboxContainer.getChildren()) {
                if (node instanceof CheckBox cb && cb.isSelected()) {
                    selectedRooms.add((Room) cb.getUserData());
                }
            }
            LocalDate dp = dateP.getValue();
            
            if (nm.isEmpty() || ct.isEmpty() || selectedRooms.isEmpty() || dp == null) { 
                warn("Please fill all fields and select at least one room."); 
                return; 
            }
            
            // Name validation: No numeric characters
            if (nm.matches(".*\\d.*")) {
                err("Customer Name should not contain numeric characters.");
                return;
            }

            // Contact validation: numeric and at least 10 digits
            if (!ct.matches("\\d{10,}")) {
                err("Contact Number must contain only digits and be at least 10 digits long.");
                return;
            }

            // Duplicate Contact validation: check active bookings
            for (Customer b : bookings) {
                if (b.getContactNumber().equals(ct)) {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "This contact number (" + ct + ") is already registered in an active booking. Proceed anyway?",
                            ButtonType.YES, ButtonType.NO);
                    confirm.setHeaderText(null);
                    var choice = confirm.showAndWait();
                    if (choice.isEmpty() || choice.get() != ButtonType.YES) return;
                    break; 
                }
            }

            StringBuilder bookedRooms = new StringBuilder();
            for (Room room : new ArrayList<>(selectedRooms)) {
                if (room.isAvailable()) {
                    room.setAvailable(false);
                    bookings.add(new Customer(nm, ct, room.getRoomNumber(), room.getRoomType(), room.getPricePerDay(), dp));
                    bookedRooms.append(room.getRoomNumber()).append(", ");
                }
            }

            if (bookedRooms.length() > 0) {
                bookedRooms.setLength(bookedRooms.length() - 2); // Remove last comma
                DataManager.saveRooms(rooms);
                DataManager.saveBookings(bookings);
                refreshRoomList();
                updateDashboardStats();
                nameF.clear(); contF.clear(); 
                roomTable.refresh();
                info("Rooms " + bookedRooms.toString() + " booked successfully for " + nm + "!");
            }
        });

        return v;
    }

    // ===== CHECKOUT VIEW =====
    private VBox buildCheckoutView() {
        VBox v = new VBox(20);
        v.setPadding(new Insets(10));

        Label title = secTitle("Checkout");

        HBox topBox = new HBox(20);
        topBox.setPadding(new Insets(0, 0, 10, 0));
        todayRevenueLabel = new Label("₹0.00");
        VBox revCard = statCard("Today Revenue", todayRevenueLabel, GREEN);
        revCard.setPrefWidth(300);
        topBox.getChildren().add(revCard);
        
        StackPane checkoutStack = new StackPane();
        VBox.setVgrow(checkoutStack, Priority.ALWAYS);

        VBox tc = card();
        VBox.setVgrow(tc, Priority.ALWAYS);
        Label tt = cardTitle("Current Guests - Select to Checkout");

        checkoutTable = new TableView<>();
        styleTable(checkoutTable);
        VBox.setVgrow(checkoutTable, Priority.ALWAYS);

        TableColumn<Customer, String> n = new TableColumn<>("Customer"); n.setCellValueFactory(new PropertyValueFactory<>("customerName")); n.setPrefWidth(150);
        TableColumn<Customer, String> cn = new TableColumn<>("Contact"); cn.setCellValueFactory(new PropertyValueFactory<>("contactNumber")); cn.setPrefWidth(120);
        TableColumn<Customer, Number> rn = new TableColumn<>("Room No."); rn.setCellValueFactory(d -> d.getValue().roomNumberProperty()); rn.setPrefWidth(80);
        TableColumn<Customer, String> rt = new TableColumn<>("Type"); rt.setCellValueFactory(new PropertyValueFactory<>("roomType")); rt.setPrefWidth(100);
        TableColumn<Customer, LocalDate> dt = new TableColumn<>("Check-in"); dt.setCellValueFactory(d -> d.getValue().checkInDateProperty()); dt.setPrefWidth(120);

        checkoutTable.getColumns().addAll(n, cn, rn, rt, dt);
        checkoutTable.setItems(bookings);

        Button coBtn = actionBtn("Checkout Selected Guest", ACCENT);
        addDevTip(coBtn, "Concept: Multithreading & Concurrency - L474-519");
        HBox bb = new HBox(coBtn);
        bb.setPadding(new Insets(10, 0, 0, 0));
        tc.getChildren().addAll(tt, checkoutTable, bb);
        
        addDevTip(todayRevenueLabel, "Concept: Java Streams (Aggregation) - L194");

        // --- Multi-threading Concept: Loading Overlay ---
        VBox overlay = new VBox(15);
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle("-fx-background-color: rgba(15, 15, 26, 0.85); -fx-background-radius: 12;");
        overlay.setVisible(false);

        ProgressIndicator pi = new ProgressIndicator();
        pi.setPrefSize(50, 50);
        pi.setStyle("-fx-progress-color: " + ACCENT + ";");

        Label statusLabel = new Label("Processing Billing Calculations...");
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold;");

        overlay.getChildren().addAll(pi, statusLabel);
        checkoutStack.getChildren().addAll(tc, overlay);

        v.getChildren().addAll(title, topBox, checkoutStack);

        coBtn.setOnAction(e -> {
            Customer sel = checkoutTable.getSelectionModel().getSelectedItem();
            if (sel == null) { warn("Select a guest first."); return; }
            
            Alert cf = new Alert(Alert.AlertType.CONFIRMATION,
                    "Checkout " + sel.getCustomerName() + " from Room " + sel.getRoomNumber() + "?",
                    ButtonType.YES, ButtonType.NO);
            cf.setHeaderText(null);
            cf.showAndWait().ifPresent(r -> {
                if (r == ButtonType.YES) {
                    // Show processing overlay
                    overlay.setVisible(true);
                    coBtn.setDisable(true);

                    // --- Concept: Using a Thread for Background Task ---
                    new Thread(() -> {
                        try {
                            // Simulate background processing (e.g., verifying payments, generating tax report)
                            Thread.sleep(2000); 

                            double totalBill = sel.calculateTotalBill();
                            long days = ChronoUnit.DAYS.between(sel.getCheckInDate(), LocalDate.now());
                            if (days == 0) days = 1;

                            final long finalDays = days; // effectively final for Platform.runLater

                            // --- Concept: Platform.runLater to update UI safely from non-UI thread ---
                            Platform.runLater(() -> {
                                sel.setCheckoutDate(LocalDate.now());
                                Room room = findRoom(sel.getRoomNumber());
                                if (room != null) room.setAvailable(true);
                                
                                bookings.remove(sel);
                                history.add(sel);
                                
                                DataManager.saveRooms(rooms);
                                DataManager.saveBookings(bookings);
                                DataManager.saveHistory(history);
                                
                                refreshRoomList();
                                roomTable.refresh();
                                updateDashboardStats();
                                updateTodayRevenue();

                                // Hide processing overlay
                                overlay.setVisible(false);
                                coBtn.setDisable(false);

                                Alert receipt = new Alert(Alert.AlertType.INFORMATION);
                                receipt.setTitle("Billing Receipt (Thread Processed)");
                                receipt.setHeaderText("Guest Checkout: " + sel.getCustomerName());
                                receipt.setContentText("Room No: " + sel.getRoomNumber() + "\n" +
                                                    "Days Stayed: " + finalDays + " (min 1)\n" +
                                                    "Price per Day: ₹" + sel.getPricePerDay() + "\n\n" +
                                                    "TOTAL AMOUNT: ₹" + totalBill);
                                receipt.showAndWait();
                            });
                        } catch (InterruptedException ex) {
                            ex.printStackTrace();
                        }
                    }).start();
                }
            });
        });
        return v;
    }

    private VBox buildSearchView() {
        VBox v = new VBox(20);
        v.setPadding(new Insets(10));
        Label title = secTitle("Search Guests");

        VBox card = card();
        HBox hb = new HBox(15);
        hb.setAlignment(Pos.CENTER_LEFT);
        TextField searchF = field("Enter Guest Name...");
        searchF.setPrefWidth(300);
        Button searchB = actionBtn("Search", ACCENT);
        hb.getChildren().addAll(lbl("Search by Name:"), searchF, searchB);
        card.getChildren().add(hb);

        VBox tc = card();
        VBox.setVgrow(tc, Priority.ALWAYS);
        Label tt = cardTitle("Search Results");

        TableView<Customer> searchTable = new TableView<>();
        styleTable(searchTable);
        VBox.setVgrow(searchTable, Priority.ALWAYS);

        TableColumn<Customer, String> n = new TableColumn<>("Customer Name");
        n.setCellValueFactory(d -> d.getValue().customerNameProperty());
        
        TableColumn<Customer, String> s = new TableColumn<>("Status");
        s.setCellValueFactory(d -> new SimpleStringProperty(bookings.contains(d.getValue()) ? "ACTIVE" : "PAST"));
        s.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else {
                    setText(item);
                    setStyle("-fx-text-fill:" + (item.equals("ACTIVE") ? GREEN : MUTED) + ";-fx-font-weight:bold;");
                }
            }
        });

        TableColumn<Customer, Number> r = new TableColumn<>("Room");
        r.setCellValueFactory(d -> d.getValue().roomNumberProperty());

        TableColumn<Customer, LocalDate> cin = new TableColumn<>("Check-in");
        cin.setCellValueFactory(d -> d.getValue().checkInDateProperty());

        TableColumn<Customer, LocalDate> cout = new TableColumn<>("Check-out");
        cout.setCellValueFactory(d -> d.getValue().checkoutDateProperty());

        searchTable.getColumns().addAll(n, s, r, cin, cout);

        Button profileB = actionBtn("Open Profile", PURPLE);
        profileB.setDisable(true);

        searchTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> profileB.setDisable(newV == null));

        tc.getChildren().addAll(tt, searchTable, new HBox(profileB));
        v.getChildren().addAll(title, card, tc);

        searchB.setOnAction(e -> {
            String query = searchF.getText().trim().toLowerCase();
            if (query.isEmpty()) { warn("Please enter a name to search."); return; }
            
            ObservableList<Customer> results = FXCollections.observableArrayList();
            bookings.stream().filter(c -> c.getCustomerName().toLowerCase().contains(query)).forEach(results::add);
            history.stream().filter(c -> c.getCustomerName().toLowerCase().contains(query)).forEach(results::add);
            
            searchTable.setItems(results);
            if (results.isEmpty()) info("No guests found with name: " + query);
        });

        profileB.setOnAction(e -> {
            Customer sel = searchTable.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            
            String status = bookings.contains(sel) ? "Currently Staying" : "Checked Out";
            Alert profile = new Alert(Alert.AlertType.INFORMATION);
            profile.setTitle("Guest Profile: " + sel.getCustomerName());
            profile.setHeaderText("Detailed Stay Information");
            profile.setContentText(
                "Name: " + sel.getCustomerName() + "\n" +
                "Contact: " + sel.getContactNumber() + "\n" +
                "Status: " + status + "\n\n" +
                "Room Details:\n" +
                "  - Room No: " + sel.getRoomNumber() + " (" + sel.getRoomType() + ")\n" +
                "  - Price/Day: ₹" + sel.getPricePerDay() + "\n\n" +
                "Stay Details:\n" +
                "  - Checked In: " + sel.getCheckInDate() + "\n" +
                "  - Checked Out: " + (sel.getCheckoutDate() != null ? sel.getCheckoutDate() : "N/A") + "\n\n" +
                "Total Billing: ₹" + sel.calculateTotalBill()
            );
            profile.showAndWait();
        });

        return v;
    }

   
    private VBox buildUpdateView() {
        VBox v = new VBox(20);
        v.setPadding(new Insets(10));
        Label title = secTitle("Update Guest Details");

        VBox tc = card();
        VBox.setVgrow(tc, Priority.ALWAYS);
        Label tt = cardTitle("Active Guests List");

        TableView<Customer> updateTable = new TableView<>();
        styleTable(updateTable);
        VBox.setVgrow(updateTable, Priority.ALWAYS);

        TableColumn<Customer, String> n = new TableColumn<>("Customer Name");
        n.setCellValueFactory(d -> d.getValue().customerNameProperty());
        TableColumn<Customer, String> c = new TableColumn<>("Contact Number");
        c.setCellValueFactory(d -> d.getValue().contactNumberProperty());
        TableColumn<Customer, Number> r = new TableColumn<>("Room No.");
        r.setCellValueFactory(d -> d.getValue().roomNumberProperty());

        updateTable.getColumns().addAll(n, c, r);
        updateTable.setItems(bookings);

        VBox form = card();
        Label ft = cardTitle("Edit Selected Guest Info");
        GridPane g = new GridPane();
        g.setHgap(15); g.setVgap(12); g.setPadding(new Insets(15, 0, 0, 0));

        TextField nameF = field("New Name");
        TextField contF = field("New Contact");
        Button saveB = actionBtn("Update Details", GREEN);
        saveB.setDisable(true);

        g.add(lbl("Customer Name:"), 0, 0); g.add(nameF, 1, 0);
        g.add(lbl("Contact Number:"), 2, 0); g.add(contF, 3, 0);
        g.add(saveB, 1, 1);
        form.getChildren().addAll(ft, g);

        updateTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                nameF.setText(newV.getCustomerName());
                contF.setText(newV.getContactNumber());
                saveB.setDisable(false);
            } else {
                nameF.clear(); contF.clear(); saveB.setDisable(true);
            }
        });

        saveB.setOnAction(e -> {
            Customer sel = updateTable.getSelectionModel().getSelectedItem();
            if (sel == null) return;

            String nm = nameF.getText().trim();
            String ct = contF.getText().trim();

            if (nm.isEmpty() || ct.isEmpty()) { warn("Fields cannot be empty."); return; }
            if (nm.matches(".*\\d.*")) { err("Name cannot contain numbers."); return; }
            if (!ct.matches("\\d{10,}")) { err("Contact must be at least 10 digits."); return; }

            sel.setCustomerName(nm);
            sel.setContactNumber(ct);
            DataManager.saveBookings(bookings);
            updateTable.refresh();
            if (bookingTable != null) bookingTable.refresh();
            if (checkoutTable != null) checkoutTable.refresh();
            info("Details updated successfully for " + nm);
        });

        tc.getChildren().addAll(tt, updateTable);
        v.getChildren().addAll(title, tc, form);
        return v;
    }

    // ===== HELPERS =====
    private Label secTitle(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-text-fill:" + TXT + ";-fx-font-size:24;-fx-font-weight:bold;");
        return l;
    }
    private Label cardTitle(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-text-fill:" + ACCENT + ";-fx-font-size:16;-fx-font-weight:bold;");
        return l;
    }
    private VBox card() {
        VBox c = new VBox(10);
        c.setPadding(new Insets(20));
        c.setStyle("-fx-background-color:" + CARD + ";-fx-background-radius:12;");
        return c;
    }
    private Label lbl(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-text-fill:" + MUTED + ";-fx-font-size:13;");
        return l;
    }
    private TextField field(String p) {
        TextField f = new TextField();
        f.setPromptText(p);
        f.setPrefWidth(180);
        f.setStyle("-fx-background-color:" + FIELD + ";-fx-text-fill:" + TXT + ";-fx-prompt-text-fill:#555577;-fx-background-radius:6;-fx-padding:8 12;");
        return f;
    }
    private <T> void styleCombo(ComboBox<T> c) {
        c.setPrefWidth(180);
        c.setStyle("-fx-background-color:" + FIELD + ";-fx-background-radius:6;-fx-padding:4 8;");
    }
    private Button actionBtn(String t, String col) {
        Button b = new Button(t);
        b.setStyle("-fx-background-color:" + col + ";-fx-text-fill:white;-fx-font-size:13;-fx-font-weight:bold;-fx-background-radius:8;-fx-padding:8 20;-fx-cursor:hand;");
        return b;
    }
    private Button smallBtn(String t) {
        Button b = new Button(t);
        b.setStyle("-fx-background-color:" + FIELD + ";-fx-text-fill:" + TXT + ";-fx-font-size:12;-fx-background-radius:6;-fx-padding:6 14;-fx-cursor:hand;");
        return b;
    }
    private <T> void styleTable(TableView<T> t) {
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label("No data"));
    }

    private void refreshRoomList() {
        if (roomCheckboxContainer == null) return;
        roomCheckboxContainer.getChildren().clear();
        for (Room r : rooms) {
            if (r.isAvailable()) {
                CheckBox cb = new CheckBox("Room " + r.getRoomNumber() + " (" + r.getRoomType() + ") - ₹" + r.getPricePerDay());
                cb.setUserData(r);
                cb.setStyle("-fx-text-fill: white; -fx-font-size: 14; -fx-padding: 5; -fx-cursor: hand;");
                roomCheckboxContainer.getChildren().add(cb);
            }
        }
    }
    private Room findRoom(int n) {
        for (Room r : rooms) if (r.getRoomNumber() == n) return r;
        return null;
    }
    private void info(String m) { new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK).showAndWait(); }
    private void warn(String m) { new Alert(Alert.AlertType.WARNING, m, ButtonType.OK).showAndWait(); }
    private void err(String m) { new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }

    private void addDevTip(javafx.scene.Node n, String msg) {
        Tooltip t = new Tooltip("\uD83D\uDDA5\uFE0F " + msg);
        t.setStyle("-fx-background-color: #e94560; -fx-text-fill: white; -fx-font-weight: bold;");
        Tooltip.install(n, t);
    }

    private void loadData() {
        rooms.setAll(DataManager.loadRooms());
        bookings.setAll(DataManager.loadBookings());
        history.setAll(DataManager.loadHistory());
        if (rooms.isEmpty()) addSampleData();
        refreshRoomList();
        updateDashboardStats();
        updateTodayRevenue();
    }

    private void addSampleData() {
        rooms.addAll(
            new Room(101, "Single", 1500), new Room(102, "Single", 1500),
            new Room(201, "Double", 2500), new Room(202, "Double", 2500),
            new Room(301, "Deluxe", 4500), new Room(302, "Deluxe", 4500)
        );
        DataManager.saveRooms(rooms);
        refreshRoomList();
    }

    public static void main(String[] args) { launch(args); }
}
