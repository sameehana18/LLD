package assignment2;

public class Car
    extends Vehicle
{
    
    // fields
    private int numSeats;

    private static final int DISCOUNT_PERCENT = 10;

    public Car(
        int vehicleId,
        String brand,
        String model,
        int basePricePerDay,
        int numSeats
    ){
        super(
            vehicleId,
            brand,
            model,
            basePricePerDay
        );
        this.numSeats = numSeats;
    }
    
    public int getNumSeats(){
        return this.numSeats;
    }

    public void setNumSeats(int seats){
        this.numSeats = seats;
    }

    @Override 
    public int calculateRentalCost(int days){
        int rent = this.getBasePricePerDay() * days;

        if(days > 7){
            rent = rent - (rent * DISCOUNT_PERCENT / 100);
        }

        return rent;
    }

    @Override
    public String toString() {
        return super.toString() + " | Seats: " + numSeats;
    }
}
