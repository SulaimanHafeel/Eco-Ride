import java.util.ArrayList;
import java.util.List;

public class VehicleRepository {
    private List<Vehicle> vehicles = new ArrayList<>();

    public void addVehicle(Vehicle v) {
        vehicles.add(v);
    }

    public boolean deleteVehicle(String carId) {
        return vehicles.removeIf(v -> v.getCarId().equalsIgnoreCase(carId));
    }

    public Vehicle findById(String carId) {
        for (Vehicle v : vehicles) {
            if (v.getCarId().equalsIgnoreCase(carId)) {
                return v;
            }
        }
        return null;
    }

    public List<Vehicle> getAll() {
        return vehicles;
    }
}
