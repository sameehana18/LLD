package assignment2;

public interface Rentable {
    
    public String rent(String customerName, int days);

    public String returnVehicle();

    public boolean isAvailable();
} 
