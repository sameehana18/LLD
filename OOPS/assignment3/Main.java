package assignment3;

import java.util.List;
import java.util.Map;

public class Main {
    
    public static void main(String [] args){

        // 1. Set up a restaurant with 8+ menu items across categories

        // create menu items
        MenuItem tomatoSoup = new MenuItem("M001", "Tomato Soup", 120, MenuItemCategory.STARTER);
        MenuItem paneerTikka = new MenuItem("M002", "Paneer Tikka", 220, MenuItemCategory.STARTER);

        MenuItem vegBiryani = new MenuItem("M003", "Veg Biryani", 250, MenuItemCategory.MAIN_COURSE);
        MenuItem butterChicken = new MenuItem("M004", "Butter Chicken", 350, MenuItemCategory.MAIN_COURSE);

        MenuItem chocolateBrownie = new MenuItem("M005", "Chocolate Brownie", 150, MenuItemCategory.DESSERT);
        MenuItem gulabJamun = new MenuItem("M006", "Gulab Jamun", 100, MenuItemCategory.DESSERT);

        MenuItem freshLimeSoda = new MenuItem("M007", "Fresh Lime Soda", 80, MenuItemCategory.BEVERAGE);
        MenuItem mangoMilkshake = new MenuItem("M008", "Mango Milkshake", 140, MenuItemCategory.BEVERAGE);

        // MenuItem chocoLavaCake = new MenuItem("M009", "Choco Lava Cake", 185, MenuItemCategory.DESSERT);

        // create a restaurant
        Restaurant restaurant = new Restaurant("Odessey");

        // add items to the restaurant menu
        System.out.println(restaurant.addMenuItem(tomatoSoup));
        System.out.println(restaurant.addMenuItem(paneerTikka));

        System.out.println(restaurant.addMenuItem(vegBiryani));
        System.out.println(restaurant.addMenuItem(butterChicken));

        System.out.println(restaurant.addMenuItem(chocolateBrownie));
        System.out.println(restaurant.addMenuItem(gulabJamun));

        System.out.println(restaurant.addMenuItem(freshLimeSoda));
        System.out.println(restaurant.addMenuItem(mangoMilkshake));

        System.out.println();

        // print the menu
        printMenu(restaurant.getMenu());

        // print the menu by category BEVERAGE
        printMenu(restaurant.getMenuByCategory(MenuItemCategory.BEVERAGE));


        // try to add an item that is already present
        System.out.println(restaurant.addMenuItem(tomatoSoup));
        System.out.println();

        // remove menu item twice
        System.out.println(restaurant.removeMenuItem("M004"));
        System.out.println();
        System.out.println(restaurant.removeMenuItem("M004"));
        System.out.println();


        System.out.println("--------------------------------------------------");
        System.out.println();
        // 2. Create a cart, add items, update quantities, remove an item
        System.out.println("[CART]");
        System.out.println();

        // create a cart
        Cart cart = new Cart(restaurant);

        // add some items to the cart
        System.out.println(cart.addItem(paneerTikka, 1));
        System.out.println();
        System.out.println(cart.addItem(vegBiryani, 2));
        System.out.println();

        // print the cart
        printCart(cart.getCart());

        // trying to add an item that is not in the menu
        System.out.println(cart.addItem(butterChicken, 3));
        System.out.println();

        // update quantities
        System.out.println(cart.updateQuantity("M002", 2));
        System.out.println();
        System.out.println(cart.updateQuantity("M003", 1));
        System.out.println();

        // update cart to a negative number
        System.out.println(cart.updateQuantity("M002", -67));
        System.out.println();

        // remove items
        System.out.println(cart.removeItem("M002"));
        System.out.println();
        System.out.println(cart.removeItem("M002"));
        System.out.println();

        System.out.println("--------------------------------------------------");
        System.out.println();

        // 3. Place an order with a percentage discount
        System.out.println("[ORDER]");
        System.out.println();

        Customer samee = new Customer("Samee", "sam@gmail.com", "0000000");
        Customer john = new Customer("John", "a@gmail.com", "111211");

        Cart sameeCart = new Cart(restaurant);
        sameeCart.addItem(paneerTikka, 2);
        sameeCart.addItem(vegBiryani, 1);
        sameeCart.addItem(mangoMilkshake, 1);

        Cart johnCart = new Cart(restaurant);
        johnCart.addItem(tomatoSoup, 1);
        johnCart.addItem(gulabJamun, 1);

        // create an order manager.
        OrderManager orderManager = new OrderManager();

        Order sameeOrder = orderManager.createOrder(samee, sameeCart.getCartList());
        Order johnOrder = orderManager.createOrder(john, johnCart.getCartList());
        System.out.println();

        // 3. Place orders with discounts
        System.out.println(sameeOrder.placeOrder(sameeCart, DiscountType.PERCENTAGE));

        // 4. Place another order with a flat discount
        System.out.println(johnOrder.placeOrder(johnCart, DiscountType.FLAT));

        // 5. Advance orders through statuses
        System.out.println(sameeOrder.updateStatus(OrderStatus.PREPARING));
        System.out.println(sameeOrder.updateStatus(OrderStatus.OUT_FOR_DELIVERY));
        System.out.println(sameeOrder.updateStatus(OrderStatus.DELIVERED));

        System.out.println();

        System.out.println(johnOrder.updateStatus(OrderStatus.PREPARING));
        System.out.println(johnOrder.updateStatus(OrderStatus.OUT_FOR_DELIVERY));

        // 6. Try invalid transitions (e.g., cancel a delivered order)
        System.out.println(orderManager.cancelOrder(sameeOrder.getOrderId()));

        System.out.println();

        System.out.println(orderManager.cancelOrder(johnOrder.getOrderId()));

        System.out.println();

        // 7. Print order summaries
        System.out.println(sameeOrder.getOrderSummary());

        System.out.println();

        System.out.println(johnOrder.getOrderSummary());
    }

    public static void printMenu(List<MenuItem> list){
        for(MenuItem t : list){
            System.out.println(t.getMenuItemName() + " ");
        }
        System.out.println();
    }

    public static void printCart(Map<String, CartItem> map) {
        for (Map.Entry<String, CartItem> entry : map.entrySet()) {
            System.out.println("Key: " + entry.getKey() + ", Value: " + entry.getValue().getMenuItem().getMenuItemName());
        }
        System.out.println();
    }
}
