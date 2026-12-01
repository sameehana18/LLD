package assignment2;

import java.util.List;

public class Main {
    
    public static void main(String[] args){

        // create some vehicles
        // Cars
        Car toyotaCamry = new Car(101, "Toyota", "Camry", 60, 5);
        Car teslaModel3 = new Car(102, "Tesla", "Model 3", 95, 5);

        // Bikes
        Bike yamahaR15 = new Bike(201, "Yamaha", "YZF-R15", 30, 155);
        Bike royalEnfieldClassic = new Bike(202, "Royal Enfield", "Classic 350", 40, 350);

        // Trucks
        Truck fordF150 = new Truck(301, "Ford", "F-150", 120, 3);
        Truck volvoHauler = new Truck(302, "Volvo", "FH16", 250, 25);

        RentalService rentalService = new RentalService();

        // create a fleet of mixed vehicles
        System.out.println(rentalService.addVehicle(toyotaCamry));
        System.out.println(rentalService.addVehicle(teslaModel3));
        System.out.println(rentalService.addVehicle(yamahaR15));
        System.out.println(rentalService.addVehicle(royalEnfieldClassic));
        System.out.println(rentalService.addVehicle(fordF150));
        System.out.println(rentalService.addVehicle(volvoHauler));

        System.out.println();
        System.out.println();

        System.out.println(teslaModel3.getVehicleInfo());
        System.out.println();

        System.out.println();
        System.out.println();


        // list available vehicles
        List<Vehicle> availableVehicles = rentalService.listAvailableVehicles();
        for(Vehicle v : availableVehicles){
            System.out.print(v.getModel() + " ");
        }
        System.out.println();

        // rent some, return some
        System.out.println(rentalService.rentVehicle(201, "Samee", 5));
        System.out.println(rentalService.rentVehicle(101, "Samee", 5));
        System.out.println(rentalService.rentVehicle(102, "Samee", 5));
        System.out.println(rentalService.rentVehicle(202, "Samee", 5));
        System.out.println(rentalService.rentVehicle(302, "Samee", 5));

        System.out.println();

        //renting vehicle that does not exist
        System.out.println(rentalService.rentVehicle(1000, "Haha", 5));

        System.out.println();

        // renting vehicle for 0 days
        System.out.println(rentalService.rentVehicle(101, "Samee", 0));

        System.out.println();

        // Try to rent an already rented vehicle
        System.out.println(rentalService.rentVehicle(201, "Murty", 1));

        System.out.println();

        // return some vehicles
        System.out.println(rentalService.returnVehicle(201));
        System.out.println(rentalService.returnVehicle(101));
        System.out.println(rentalService.returnVehicle(202));
        System.out.println(rentalService.returnVehicle(302));

        System.out.println();

        // return an already returned/available vehicle
        System.out.println(rentalService.returnVehicle(302));
        
        System.out.println();
        
        // Print invoices
        System.out.println(rentalService.generateInvoice(201, 5));
        System.out.println(rentalService.generateInvoice(102, 15));
        System.out.println(rentalService.generateInvoice(302, 30));
    }
}
