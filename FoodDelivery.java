/*

Food Delivery Design

*/

import lombok.*;
import java.utils.*;

enum OrderStatus{
    PLACED,
    ASSIGNING,
    DELIVERING,
    DELIVERED,
    CANCELLED
}

@Getter
class Customer{
    private String customerId;
    private String name;
    private List<Order> orders;
    
    public Customer(String customerId, String name){
        this.customerId = customerId;
        this.name = name;
    }
    
    public void addOrder(Order order){
        this.orders.add(order);
    }
}

@Getter
@AllArgsConstructor
class MenuItem{
    private String itemId;
    private String name;
    private String description;
    private BigDecimal price;
}


class Menu{
    private List<MenuItem> items;
    
    public Menu() {
        this.items = new ArrayList<>();
    }
    
    public void addItem(MenuItem item) {
        items.add(item);
    }
    
    public List<MenuItem> getItems() {
        return items;
    }
}

class OrderItem{
    private MenuItem menuItem;
    private int quantity;
    
    
    public OrderItem(MenuItem menuItem, int quantity){
        this.menuItem = menuItem;
        this.quantity = quantity;
    }
    
    public BigDecimal getTotalPrice(){
        return quantity * menuItem.getPrice();
    }
    
}


@Getter
class Order{
    private String orderId;
    private List<OrderItems> items;
    private Customer customer;
    private OrderStatus status;
    private double totalAmount;
    private Restaurant restaurant;
    
    
    public Order(String orderId, Customer customer, Restaurant restaurant) {
        this.orderId = orderId;
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = new ArrayList<>();
        this.status = OrderStatus.PLACED;
        this.totalAmount = 0.0;
    }
    
    public void addItem(OrderItem item) {
        items.add(item);
        totalAmount += item.getTotalPrice();
    }
    
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
    
    public void markAsDelivered() {
        setStatus(OrderStatus.DELIVERED);
    }

}


@AllArgsConstructor
@Getter
class Restaraunt{
    private String restaurantId;
    private String name;
    private String address;
    private Menu menu;
}


@Getter
class Payment{
    private String paymentId;
    private double amount;
    private String paymentMethod;
    private boolean isSuccessful;
    
    public Payment(String paymentId, double amount, String paymentMethod) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.isSuccessful = false;
    }
    
    public void markAsSuccessful() { isSuccessful = true; }
}

class RestaurantCatalog {
    private static RestaurantCatalog instance;
    private Map<String, Restaurant> restaurants;
    
    private RestaurantCatalog() {
        this.restaurants = new HashMap<>();
    }
    
    public static RestaurantCatalog getInstance() {
        if (instance == null) {
            instance = new RestaurantCatalog();
        }
        return instance;
    }
    
    public void addRestaurant(Restaurant restaurant) {
        restaurants.put(restaurant.getRestaurantId(), restaurant);
    }
    
    public Restaurant getRestaurantById(String restaurantId) {
        return restaurants.get(restaurantId);
    }
    
    public Collection<Restaurant> getAllRestaurants() {
        return restaurants.values();
    }
}




class AuthenticationSerive{
    private static AuthenticationSerive instance;
    private Map<String, Customer> customerDB;

    private AuthenticationSerive(){
        this.customerDB = new HashMap<>();
    }
    
    public static synchronized AuthenticationService getInstance() {
        if (instance == null) {
            instance = new AuthenticationService();
        }
        return instance;
    }
    
    public Customer authenticate(String email, String password) {
        Customer customer = customerDB.get(email);
        if (customer != null && customer.getPassword().equals(password)) {
            return customer;
        }
        return null;
    }
    
}

interface PaymentStrategy {
    Payment processPayment(double amount);
}


class CreditCardPaymentStrategy implements PaymentStrategy {
    @Override
    public Payment processPayment(double amount) {
        Payment payment = new Payment(UUID.randomUUID().toString(), amount, "CreditCard");
        payment.markAsSuccessful();
        System.out.println("Processed Credit Card payment for $" + amount);
        return payment;
    }
}


class PayPalPaymentStrategy implements PaymentStrategy {
    @Override
    public Payment processPayment(double amount) {
        Payment payment = new Payment(UUID.randomUUID().toString(), amount, "PayPal");
        payment.markAsSuccessful();
        System.out.println("Processed PayPal payment for $" + amount);
        return payment;
    }
}

class PaymentService {
    private static PaymentService instance;
    private PaymentStrategy paymentStrategy;
    
    private PaymentService() {
        this.paymentStrategy = new CreditCardPaymentStrategy();
    }
    
    public static synchronized PaymentService getInstance() {
        if (instance == null) {
            instance = new PaymentService();
        }
        return instance;
    }
    
    public void setPaymentStrategy(PaymentStrategy strategy) {
        this.paymentStrategy = strategy;
    }
    
    public Payment processPayment(double amount) {
        return paymentStrategy.processPayment(amount);
    }
}

interface OrderObserver {
    void update(Order order, String message);
}

class MobileOrderObserver implements OrderObserver {
    @Override
    public void update(Order order, String message) {
        System.out.println("Mobile Notification to " + order.getCustomer().getEmail() +
                           ": Order " + order.getOrderId() + " - " + message);
    }
}

class OrderManager {
    private static OrderManager instance;
    private List<OrderObserver> observers;
    
    private OrderManager() {
        this.observers = new ArrayList<>();
    }
    
    public static synchronized OrderManager getInstance() {
        if (instance == null) {
            instance = new OrderManager();
        }
        return instance;
    }
    
    public void registerObserver(OrderObserver observer) {
        observers.add(observer);
    }
    
    private void notifyObservers(Order order, String message) {
        for (OrderObserver observer : observers) {
            observer.update(order, message);
        }
    }
    
}


