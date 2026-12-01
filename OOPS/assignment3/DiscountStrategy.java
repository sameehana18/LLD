package assignment3;

public interface DiscountStrategy {

    public double applyDiscount(double totalAmount);

    /*
        FlatDiscount — subtracts a fixed amount (e.g., ₹50 off)
        PercentageDiscount — subtracts a percentage (e.g., 20% off)
        NoDiscount — returns the total as-is
    */
}
