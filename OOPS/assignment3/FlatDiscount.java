package assignment3;

public class FlatDiscount
    implements DiscountStrategy
{
    private final double discountAmount;
    
    public FlatDiscount(double amount){
        this.discountAmount = amount;
    }

    @Override
    public double applyDiscount(double totalAmount){
        return Math.max(0, totalAmount - discountAmount);
    }
}