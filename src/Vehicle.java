import java.text.DecimalFormat;

public abstract class Vehicle {
    private String carId;
    private String model;
    private String category;
    private double dailyRentalPrice;
    private int freeKmPerDay;
    private double extraKmCharge;
    private double taxRate; // e.g. 0.10 = 10%
    private boolean available;

    public static final double DEPOSIT = 5000.0; // LKR

    protected Vehicle(String carId,
                      String model,
                      String category,
                      double dailyRentalPrice,
                      int freeKmPerDay,
                      double extraKmCharge,
                      double taxRate) {
        this.carId = carId;
        this.model = model;
        this.category = category;
        this.dailyRentalPrice = dailyRentalPrice;
        this.freeKmPerDay = freeKmPerDay;
        this.extraKmCharge = extraKmCharge;
        this.taxRate = taxRate;
        this.available = true;
    }

    // Encapsulation: getters / setters
    public String getCarId() { return carId; }
    public void setCarId(String carId) { this.carId = carId; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getCategory() { return category; }

    public double getDailyRentalPrice() { return dailyRentalPrice; }
    public void setDailyRentalPrice(double dailyRentalPrice) {
        this.dailyRentalPrice = dailyRentalPrice;
    }

    public int getFreeKmPerDay() { return freeKmPerDay; }

    public double getExtraKmCharge() { return extraKmCharge; }

    public double getTaxRate() { return taxRate; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    // Polymorphic calculation – can be overridden if needed
    public double calculateUsageAmount(int days, int totalKm) {
        double basePrice = dailyRentalPrice * days;

        // Discount for >= 7 days (before tax)
        if (days >= 7) {
            basePrice *= 0.90; // 10% discount
        }

        int freeKm = freeKmPerDay * days;
        int extraKm = Math.max(0, totalKm - freeKm);
        double extraKmCost = extraKm * extraKmCharge;

        double subtotal = basePrice + extraKmCost;
        double tax = subtotal * taxRate;

        return subtotal + tax;
    }

    public String shortInfo() {
        DecimalFormat df = new DecimalFormat("#,###.00");
        return "[" + carId + "] " + model + " | " + category +
               " | Daily: LKR " + df.format(dailyRentalPrice) +
               " | Free/Day: " + freeKmPerDay + "km" +
               " | Available: " + (available ? "Yes" : "No");
    }
}
