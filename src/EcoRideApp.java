import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class EcoRideApp {

    private static VehicleRepository vehicleRepo = new VehicleRepository();
    private static BookingRepository bookingRepo = new BookingRepository();
    private static Scanner scanner = new Scanner(System.in);
    private static DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        seedVehicles();

        boolean running = true;
        while (running) {
            System.out.println("=== EcoRide Car Rental System ===");
            System.out.println("1. Customer Portal");
            System.out.println("2. Admin Portal");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    customerMenu();
                    break;
                case "2":
                    adminMenu();
                    break;
                case "0":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
            System.out.println();
        }
    }

    // ------------------------------------ CUSTOMER FLOW

    private static void customerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("--- Customer Portal ---");
            System.out.println("1. Book a vehicle");
            System.out.println("2. Return a vehicle");
            System.out.println("3. Search booking by name");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    handleBooking();
                    break;
                case "2":
                    handleReturn();
                    break;
                case "3":
                    searchBookingByName();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
            System.out.println();
        }
    }

    private static void handleBooking() {
        System.out.println(">>> New Booking <<<");
        // Customer registration
        System.out.print("NIC/Passport: ");
        String nic = scanner.nextLine();
        System.out.print("Name        : ");
        String name = scanner.nextLine();
        System.out.print("Contact No. : ");
        String contact = scanner.nextLine();
        System.out.print("Email       : ");
        String email = scanner.nextLine();
        Customer customer = new Customer(nic, name, contact, email);

        // Show available vehicles
        System.out.println("Available vehicles:");
        for (Vehicle v : vehicleRepo.getAll()) {
            if (v.isAvailable()) {
                System.out.println(v.shortInfo());
            }
        }

        System.out.print("Enter Car ID to book: ");
        String carId = scanner.nextLine();
        Vehicle vehicle = vehicleRepo.findById(carId);
        if (vehicle == null || !vehicle.isAvailable()) {
            System.out.println("Vehicle not found or not available.");
            return;
        }

        // Dates
        try {
            System.out.print("Start date (yyyy-MM-dd): ");
            LocalDate start = LocalDate.parse(scanner.nextLine(), DATE_FMT);

            System.out.print("End date   (yyyy-MM-dd): ");
            LocalDate end = LocalDate.parse(scanner.nextLine(), DATE_FMT);

            if (!end.isAfter(start)) {
                System.out.println("End date must be after start date.");
                return;
            }

            LocalDate today = LocalDate.now();
            if (start.isBefore(today.plusDays(3))) {
                System.out.println("Booking must be at least 3 days in advance.");
                return;
            }

            long days = java.time.temporal.ChronoUnit.DAYS.between(start, end);

            System.out.print("Estimated total km for trip: ");
            int km = Integer.parseInt(scanner.nextLine());

            // Cost estimate
            double usage = vehicle.calculateUsageAmount((int) days, km);
            double estimatePayNow = Vehicle.DEPOSIT; // deposit at booking time

            System.out.println(">>> COST ESTIMATE <<<");
            System.out.println("Usage + tax (at return): LKR " + usage);
            System.out.println("Deposit payable now    : LKR " + Vehicle.DEPOSIT);
            System.out.println("(At return, final invoice will deduct the deposit.)");

            System.out.print("Confirm booking? (y/n): ");
            String conf = scanner.nextLine();
            if (!conf.equalsIgnoreCase("y")) {
                System.out.println("Booking cancelled.");
                return;
            }

            String bookingId = "B" + (bookingRepo.getAll().size() + 1);
            Booking booking = new Booking(bookingId,
                    customer, vehicle, start, end, km);

            bookingRepo.addBooking(booking);
            vehicle.setAvailable(false); // manage availability

            System.out.println("Booking confirmed. ID: " + bookingId);
            System.out.println("Deposit to collect: LKR " + estimatePayNow);

        } catch (Exception e) {
            System.out.println("Invalid date or input. Booking failed.");
        }
    }

    private static void handleReturn() {
        System.out.println(">>> Return Vehicle <<<");
        System.out.print("Enter Booking ID: ");
        String bid = scanner.nextLine();

        Booking booking = bookingRepo.findById(bid);
        if (booking == null) {
            System.out.println("Booking not found.");
            return;
        }
        if (booking.isReturned()) {
            System.out.println("Vehicle already returned.");
            return;
        }

        System.out.print("Actual total km driven: ");
        int actualKm = Integer.parseInt(scanner.nextLine());

        // Mark return & free vehicle
        booking.setReturned(true);
        booking.getVehicle().setAvailable(true);

        String invoice = booking.generateInvoice(actualKm);
        System.out.println(invoice);
    }

    private static void searchBookingByName() {
        System.out.print("Enter customer name (part or full): ");
        String name = scanner.nextLine();
        List<Booking> list = bookingRepo.findByCustomerName(name);
        if (list.isEmpty()) {
            System.out.println("No bookings found.");
        } else {
            for (Booking b : list) {
                System.out.println(b.shortInfo());
            }
        }
    }

    // ------------------------------------ ADMIN FLOW

    private static void adminMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("--- Admin Portal ---");
            System.out.println("1. Add vehicle");
            System.out.println("2. Update vehicle availability");
            System.out.println("3. Delete vehicle");
            System.out.println("4. View all vehicles");
            System.out.println("5. View all bookings");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    adminAddVehicle();
                    break;
                case "2":
                    adminUpdateAvailability();
                    break;
                case "3":
                    adminDeleteVehicle();
                    break;
                case "4":
                    adminViewVehicles();
                    break;
                case "5":
                    adminViewBookings();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
            System.out.println();
        }
    }

    private static void adminAddVehicle() {
        System.out.println(">>> Add Vehicle <<<");
        System.out.print("Car ID : ");
        String carId = scanner.nextLine();
        System.out.print("Model  : ");
        String model = scanner.nextLine();

        System.out.println("Category:");
        System.out.println("1. Compact Petrol Car");
        System.out.println("2. Hybrid Car");
        System.out.println("3. Electric Car");
        System.out.println("4. Luxury SUV");
        System.out.print("Choose: ");
        String cat = scanner.nextLine();

        Vehicle v = null;
        switch (cat) {
            case "1": v = new CompactPetrolCar(carId, model); break;
            case "2": v = new HybridCar(carId, model); break;
            case "3": v = new ElectricCar(carId, model); break;
            case "4": v = new LuxurySuv(carId, model); break;
            default:
                System.out.println("Invalid category.");
                return;
        }
        vehicleRepo.addVehicle(v);
        System.out.println("Vehicle added.");
    }

    private static void adminUpdateAvailability() {
        System.out.print("Enter Car ID: ");
        String carId = scanner.nextLine();
        Vehicle v = vehicleRepo.findById(carId);
        if (v == null) {
            System.out.println("Vehicle not found.");
            return;
        }

        System.out.println("Current status: " + (v.isAvailable() ? "Available" : "Reserved"));
        System.out.println("1. Set Available");
        System.out.println("2. Set Reserved");
        System.out.print("Choose: ");
        String c = scanner.nextLine();
        if (c.equals("1")) {
            v.setAvailable(true);
        } else if (c.equals("2")) {
            v.setAvailable(false);
        } else {
            System.out.println("Invalid choice.");
            return;
        }
        System.out.println("Status updated.");
    }

    private static void adminDeleteVehicle() {
        System.out.print("Enter Car ID to delete: ");
        String carId = scanner.nextLine();
        boolean ok = vehicleRepo.deleteVehicle(carId);
        System.out.println(ok ? "Vehicle deleted." : "Vehicle not found.");
    }

    private static void adminViewVehicles() {
        System.out.println(">>> All Vehicles <<<");
        for (Vehicle v : vehicleRepo.getAll()) {
            System.out.println(v.shortInfo());
        }
    }

    private static void adminViewBookings() {
        System.out.println(">>> All Bookings <<<");
        for (Booking b : bookingRepo.getAll()) {
            System.out.println(b.shortInfo());
        }
    }

    // ------------------------------------ SEED DATA

    private static void seedVehicles() {
       
    }
}
    