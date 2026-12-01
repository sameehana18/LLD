package assignment2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RentalService {
    
    private Map<Integer, Vehicle> vehicles;

    private static final int MIN_RENT_DAYS = 1;

    public RentalService(){
        vehicles = new HashMap<>();
    }

    public String addVehicle(Vehicle vehicle){
        vehicles.put(vehicle.getVehicleId(), vehicle);
        return "Vehicle " + vehicle.getModel() + " added successfully";
    }

    public String rentVehicle(
        int vehicleId,
        String customerName,
        int days
    ) {
        // check if vehicle exists and its availability
        Vehicle foundVehicle = findVehicleById(vehicleId);

        if(foundVehicle == null){
            return "Vehicle not found in the vehicles list";
        }

        if(days <= 0){
            return "Minimum rental duration is " + MIN_RENT_DAYS +  " day(s)";
        }

        return foundVehicle.rent(customerName, days);
    }

    public String returnVehicle(int vehicleId){

        Vehicle foundVehicle = findVehicleById(vehicleId);

        if(foundVehicle == null){
            return "Vehicle being returned is not found in the vehicles list";
        }

        return foundVehicle.returnVehicle();
    }

    public List<Vehicle> listAvailableVehicles() {
        List<Vehicle> availableVehicles = new ArrayList<>();

        for(Vehicle v : vehicles.values()){
            if(v.isAvailable()){
                availableVehicles.add(v);
            }
        }

        return Collections.unmodifiableList(availableVehicles);
    }

    public String generateInvoice(int vehicleId, int days){

        Vehicle foundVehicle = findVehicleById(vehicleId);

        if(foundVehicle == null){
            return "Vehicle not found";
        }

        if(days <= 0){
            return "Minimum rental duration is " + MIN_RENT_DAYS +  " day(s)";
        }

        int rentalCost = foundVehicle.calculateRentalCost(days);

        return "Cost for renting "
            + foundVehicle.getModel() 
            + " for " + days + " days is "
            + rentalCost;
    }

    private Vehicle findVehicleById(int id){
       return vehicles.get(id);
    }
}
