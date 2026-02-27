/*
Piza Pricing System

requirements:
- Pizza has Base (regular or thin), Toppings(cheese, pepperoni, veggies)
- Base & topping has sepcific price
- prices are store specific
- calculate price of order that includes other items like drinks
- support promotional deals like order a pizza and get anoyher for free or free drink with pizza
  or most expensive topping for free


*/



interface OrderItem{
    BigDecimal getPrice();
}

class Base implements OrderItem{
    private BigDecimal price;
    private String name;
    
    public Base(BigDecimal price, String name){
        this.price = price;
        this.name = name;
    }
    
    public String getName() {
        return name;
    }

    @Override()
    public BigDecimal getPrice() {
      return price;
    }
}

class Topping implements OrderItem{
    private BigDecimal price;
    private String name;
    
    public Topping(BigDecimal price, String name){
        this.price = price;
        this.name = name;
    }
    
    public String getName() {
        return name;
    }

    @Override()
    public BigDecimal getPrice() {
      return price;
    }
}

class Drink implements OrderItem {
    private String name;
    private BigDecimal price;

    public Drink(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }
    
    @Override()
    public BigDecimal getPrice() {
        return price;
    }
}

class Pizza implements OrderItem{
    private Base base;
    private List<Topping> toppings;
    
    public Pizza(Base b){
        this.base = b;
        this.toppings = new ArrayList<>();
    }
    
    public void addTopping(Topping t){
        this.toppings.add(t);
    }
    
    @Override()
    public BigDecimal getPrice(){
        BigDecimal price = base.getPrice();
        for(Topping t : toppings){
            price += price.add(t.getPrice());
        }
        return price;
    }
}

interface Deal{
    BigDecimal applyDiscount(Order order);
}

class BuyOneGetOneFreePizzaDeal implements Deal{
    @Override
    BigDecimal applyDiscount(Order order){
        List<Pizza> pizzas = order.getItems().stream()
                                .filter(Pizza.class::isInstance)
                                .map(Pizza.class::cast))
                                .map(Pizza::getPrice)
                                .collect(Collectors.toList());
                                
        if (pizzas.isEmpty()) return BigDecimal.ZERO;
        pizzas.sort(Comparator.revrseOrder());
        
        BigDecimal discount = BigDecimal.ZERO;
        for (int i = 1; i < prices.size(); i += 2) {
            discount = discount.add(prices.get(i));
        }
        return discount;
    }
}

class FreeDrinkWithPizzaDeal implements Deal {
    @Override
    public BigDecimal calculateDiscount(Order order) {
        boolean hasPizza = false;
        BigDecimal cheapestDrink = null;

        for (Object item : order.getItems()) {
            if (item instanceof Pizza) hasPizza = true;
            if (item instanceof Drink) {
                BigDecimal price = ((Drink) item).getPrice();
                if (price != null && (cheapestDrink == null || price.compareTo(cheapestDrink) < 0)) {
                    cheapestDrink = price;
                }
            }
        }

        if (!hasPizza || cheapestDrink == null) return BigDecimal.ZERO;
        return cheapestDrink; // discount equals the cheapest drink’s price
    }
}

class MostExpensiveToppingFreeDeal implements Deal {
    @Override
    public BigDecimal calculateDiscount(Order order) {
        BigDecimal totalDiscount = BigDecimal.ZERO;

        for (OrderItem item : order.getItems()) {
            if (!(item instanceof Pizza)) continue;

            Pizza pizza = (Pizza) item;

            BigDecimal maxToppingPrice = null;
            for (Topping t : pizza.getToppings()) {
                if (t == null || t.getPrice() == null) continue;
                BigDecimal price = t.getPrice();
                if (maxToppingPrice == null || price.compareTo(maxToppingPrice) > 0) {
                    maxToppingPrice = price;
                }
            }

            if (maxToppingPrice != null) {
                totalDiscount = totalDiscount.add(maxToppingPrice);
            }
        }

        return totalDiscount;
    }
}


class MostExpensiveToppingFreeDeal implements Deal{
    @Override
    BigDecimal applyDiscount(Order order){
        
    }
}

class Store{
    private String name;
    private Map<String, BigDecimal> basePrices;
    private Map<String, BigDecimal> toppingPrices;
    private Map<String, BigDecimal> drinkPrices;
    private List<Deal> deals;
    
    public Store(String name){
        this.name = name;
        this.basePrices = new HashMap<>();
        this.toppingPrices = new HashMap<>();
        this.drinkPrices = new HashMap<>();
        this.deals = new ArrayList<>();
        
    }
    
    public String getName(){
        return name;
    }
    
    public void addBasePrice(String name, BigDecimal price) {
        this.basePrices.put(name, price);
    }
    
    public void addToppingPrice(String name, BigDecimal price) {
        this.toppingPrices.put(name, price);
    }
    
    public void addDrinkPrice(String name, BigDecimal price) {
        this.drinkPrices.put(name, price);
    }
    
    public void addDeal(Deal deal) {
        this.deals.add(deal);
    }
    
    public Base createBase(String name){
        if(!basePrices.containsKey(name))
         throws new IllegalArgumentException("Base : " + name+ "not found");
         
         return new Base(name, basePrices.get(name));
    }
    
    public Topping createTopping(String name){
        if(!toppingPrices.containsKey(name))
         throws new IllegalArgumentException("Topping : " + name+ "not found");
         
         return new Topping(name, toppingPrices.get(name));
    }
    
    public Drink createDrink(String name){
        if(!drinkPrices.containsKey(name))
         throws new IllegalArgumentException("Drink : " + name+ "not found");
         
         return new Drink(name, drinkPrices.get(name));
    }
    
    public List<Deal> getDeals() {
        return Collections.unmodifiableList(deals);
    }
    
    public PizzaBuilder buildPizza(){
        return new PizzaBuilder(this);
    }
    
}

class PizzaBuilder{
    private Store store;
    private Base base;
    private List<Topping> toppings;
    
    public PizzaBuilder(Store store){
        this.store = store;
        this.toppings = new ArrayList<>();
    }
    
    public PizzaBuilder withBase(String baseName){
        this.base = store.createBase(baseName);
        return this;
    }
    
    public PizzaBuilder addTopping(String toppingName) {
        this.toppings.add(store.createTopping(toppingName));
        return this;
    }
    
    public Pizza build() {
        if (base == null) {
            throw new IllegalStateException("Pizza base must be selected");
        }
        Pizza pizza = new Pizza(base);
        for (Topping topping : toppings) {
            pizza.addTopping(topping);
        }
        return pizza;
    }
}


class Order{
    private Store store;
    private List<OrderItems> items;
    
    public Order(Store store) {
        this.store = store;
        this.items = new ArrayList<>();
    }
    
    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void addItem(OrderItem item) {
        this.items.add(item);
    }
    
    public BigDecimal calculateTotal() {
        BigDecimal subTotal = BigDecimal.ZERO;
        for(OrderItem item : items){
            subTotal = subTotal.add(item.getPrice());
        }
        
        BigDecimal discounts = BigDecimal.ZERO;
        for (Deal deal : store.getDeals()) {
            discounts = discounts.add(deal.calculateDiscount(this));
        }
        
        return subTotal.subtract(discounts);
    }
    
}

public class Main {
    public static void main(String[] args) {
        // Configure store
        Store londonStore = new Store("London");
        londonStore.addBasePrice("Thin Crust", new BigDecimal("5.0"));
        londonStore.addToppingPrice("Cheese", new BigDecimal("1.0"));
        londonStore.addToppingPrice("Pepperoni", new BigDecimal("2.0"));
        londonStore.addDrinkPrice("Cola", new BigDecimal("3.0"));

        londonStore.addDeal(new BuyOneGetOneFreePizzaDeal());
        londonStore.addDeal(new FreeDrinkWithPizzaDeal());
        londonStore.addDeal(new MostExpensiveToppingFreeDeal());

        // Create pizzas
        Pizza thinCrustCheesePepperoniPizza = londonStore.buildPizza()
                .withBase("Thin Crust")
                .addTopping("Cheese")
                .addTopping("Pepperoni")
                .build();

        Pizza thinCrustCheesePizza = londonStore.buildPizza()
                .withBase("Thin Crust")
                .addTopping("Cheese")
                .build();

        // Create Sides
        Drink cola = londonStore.createDrink("Cola");

        // Create order
        Order order = new Order(londonStore);
        order.addItem(thinCrustCheesePepperoniPizza);
        order.addItem(thinCrustCheesePizza);
        order.addItem(cola);

        System.out.println("-------------------------");
        System.out.println("Total Price: " + order.calculateTotal());
    }
}

