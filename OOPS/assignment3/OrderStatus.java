package assignment3;

import java.util.Map;
import java.util.Set;

public enum OrderStatus {
    PLACED, 
    PREPARING, 
    OUT_FOR_DELIVERY, 
    DELIVERED, 
    CANCELLED;

    // In OrderStatus enum or a separate validator
    private static final Map<OrderStatus, Set<OrderStatus>> VALID_TRANSITIONS = Map.of(
        PLACED,            Set.of(PREPARING, CANCELLED),
        PREPARING,         Set.of(OUT_FOR_DELIVERY, CANCELLED),
        OUT_FOR_DELIVERY,  Set.of(DELIVERED),
        DELIVERED,         Set.of(),
        CANCELLED,         Set.of()
    );

    public boolean canTransitionTo(OrderStatus nexStatus){
        return VALID_TRANSITIONS.getOrDefault(this, Set.of()).contains(nexStatus);
    }
}