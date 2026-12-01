package assignment2;

public class Truck
    extends Vehicle
{
    
    private int loadCapacityTons;

    private static final int TRUCK_COST_CONSTANT = 50;

    public Truck(
        int vehicleId,
        String brand,
        String model,
        int basePricePerDay,
        int loadCapacityTons
    ){
        super(
            vehicleId,
            brand,
            model,
            basePricePerDay
        );
        this.loadCapacityTons = loadCapacityTons;
    }

    public int getLoadCapacityTons(){
        return this.loadCapacityTons;
    }

    public void setLoadCapacityTons(int capacity){
        this.loadCapacityTons = capacity;
    }

    @Override
    public int calculateRentalCost(int days){
        return (this.getBasePricePerDay() * days)
         + (this.loadCapacityTons * TRUCK_COST_CONSTANT);
    }

    @Override
    public String toString(){
        return super.toString() + " | Load: " + loadCapacityTons;
    }
}
