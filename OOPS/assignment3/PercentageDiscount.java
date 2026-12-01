package assignment3;

public class PercentageDiscount
    implements DiscountStrategy
{
    private final double percentage;

    public PercentageDiscount(double percentage){
        this.percentage = percentage;
    }

    @Override 
    public double applyDiscount(double totalAmount){
        return totalAmount * (1 - percentage / 100.0);
    }
}
