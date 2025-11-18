import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.text.DecimalFormat;

public class Booking {
    private String bookingId;
    private Customer customer;
    private Vehicle vehicle;
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalKm;      // estimated km at booking (for estimate)
    private boolean returned; // has vehicle been returned?

    public Booking(String bookingId, Customer customer,
                   Vehicle vehicle,
                   LocalDate startDate, LocalDate endDate,
                   int totalKm) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalKm = totalKm;
        this.returned = false;
    }

    public String getBookingId() { return bookingId; }
    public Customer getCustomer() { return customer; }
    public Vehicle getVehicle() { return vehicle; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public int getTotalKm() { return totalKm; }
    public boolean isReturned() { return returned; }
    public void setReturned(boolean returned) { this.returned = returned; }

    public long getRentalDays() {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    public double calculateUsageAmount(int actualKm) {
        int kmToUse = (actualKm > 0) ? actualKm : this.totalKm;
        long days = getRentalDays();
        return vehicle.calculateUsageAmount((int) days, kmToUse);
    }

    // Generates invoice text when returned
    public String generateInvoice(int actualKm) {
        DecimalFormat df = new DecimalFormat("#,###.00");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        long days = getRentalDays();
        double usage = calculateUsageAmount(actualKm);
        double finalPayable = usage - Vehicle.DEPOSIT;
        if (finalPayable < 0) finalPayable = 0;

        StringBuilder sb = new StringBuilder();
        sb.append("========== INVOICE ==========\n");
        sb.append("Booking ID : ").append(bookingId).append("\n");
        sb.append("Customer   : ").append(customer.getName()).append("\n");
        sb.append("Vehicle    : ").append(vehicle.getCarId())
          .append(" - ").append(vehicle.getModel())
          .append(" (").append(vehicle.getCategory()).append(")\n");
        sb.append("Period     : ").append(startDate.format(fmt))
          .append(" to ").append(endDate.format(fmt))
          .append(" (").append(days).append(" days)\n");
        sb.append("Mileage    : ").append(actualKm)
          .append(" km\n");
        sb.append("-----------------------------\n");
        sb.append("Usage + Tax: LKR ").append(df.format(usage)).append("\n");
        sb.append("Deposit    : LKR ").append(df.format(Vehicle.DEPOSIT)).append("\n");
        sb.append("Payable now: LKR ").append(df.format(finalPayable)).append("\n");
        sb.append("=============================\n");
        return sb.toString();
    }

    public String shortInfo() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return bookingId + " | " + customer.getName() +
               " | " + vehicle.getCarId() +
               " | " + startDate.format(fmt) +
               " to " + endDate.format(fmt) +
               " | Returned: " + (returned ? "Yes" : "No");
    }
}
