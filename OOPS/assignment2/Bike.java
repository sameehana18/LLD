package assignment2;

public class Bike 
    extends Vehicle
{
    
    private int engineCC;

    private static final double BIKE_RENT_CONSTANT = 0.8;

    public Bike(
        int vehicleId,
        String brand,
        String model,
        int basePricePerDay,
        int engineCC
    ){
        super(
            vehicleId,
            brand,
            model,
            basePricePerDay
        );
        this.engineCC = engineCC;
    }

    public int getEngineCC(){
        return this.engineCC;
    }

    public void setEngineCC(int cc){
        this.engineCC = cc;
    }

    @Override
    public int calculateRentalCost(int days){
        return (int) (this.getBasePricePerDay() * days * BIKE_RENT_CONSTANT);
    }

    @Override
    public String toString(){
        return super.toString() + " | Engine CC: " + engineCC;
    }
}
