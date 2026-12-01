package assignment2;

public abstract class Vehicle 
    implements Rentable
{
    
    // fields
    private int vehicleId;

    private String brand;

    private String model;

    private int basePricePerDay;

    private RentalStatus status;

    private String customerName;

    private int rentalDays;

    Vehicle() {
        this.status = RentalStatus.AVAILABLE;
    }

    public int getVehicleId(){
        return this.vehicleId;
    }

    public String getBrand(){
        return this.brand;
    }

    public String getModel(){
        return this.model;
    }

    public int getBasePricePerDay(){
        return this.basePricePerDay;
    }

    public RentalStatus getStatus(){
        return this.status;
    }

    // removed setters

    public void setBasePricePerDay(int price){
        this.basePricePerDay = price;
    }

    private void setStatus(RentalStatus status){
        this.status = status;
    }

    public Vehicle(int vehicleId, String brand, String model, int basePricePerDay){
        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.basePricePerDay = basePricePerDay;
        this.status = RentalStatus.AVAILABLE;
    }

    public abstract int calculateRentalCost(int days);

    public String getVehicleInfo(){
        return this.toString();
    }

    public String rent(String customerName, int days){
        if(!this.isAvailable()){
            return "Vehicle is currently not available";
        }
        
        this.customerName = customerName;
        this.rentalDays = days;
        this.setStatus(RentalStatus.RENTED);

        return "Successfully rented " + this.getModel()
             + " to " + customerName + " for " + days + " days";
    }

    public String returnVehicle(){
        if(this.isAvailable()){
            return "You cannot return a vehicle that is already available";
        }

        this.setStatus(RentalStatus.AVAILABLE);
        return "Vehicle " + this.getModel() + " has been returned successfully";
    }

    public boolean isAvailable(){ 
        return this.getStatus() == RentalStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s %s | Base: %d/day | Status: %s",
            getClass().getSimpleName(), brand, model, basePricePerDay, status);
    }
}
