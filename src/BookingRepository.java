import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingRepository {
    private List<Booking> bookings = new ArrayList<>();

    public void addBooking(Booking b) {
        bookings.add(b);
    }

    public Booking findById(String bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId().equalsIgnoreCase(bookingId)) {
                return b;
            }
        }
        return null;
    }

    public List<Booking> findByCustomerName(String name) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getCustomer().getName().toLowerCase()
                    .contains(name.toLowerCase())) {
                result.add(b);
            }
        }
        return result;
    }

    public List<Booking> findByDate(LocalDate date) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if ((date.isEqual(b.getStartDate()) || date.isAfter(b.getStartDate())) &&
                (date.isEqual(b.getEndDate()) || date.isBefore(b.getEndDate()))) {
                result.add(b);
            }
        }
        return result;
    }

    public List<Booking> getAll() {
        return bookings;
    }
}
