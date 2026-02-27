/*
 * Amazon shopping cart: determine if a cart is qualified for free shipping given the customer Prime member status with either
 * 1) is Prime member
 * 2) total price >= 25
 
 * Fresh: is a Prime member AND total price >= 50
*/


@Data
class User{
  private String userId;
  private String name;
  
  @Default = false
  private boolean isPrimeMember;  
}

@Data
class abstract CartItem{
  private String itemID;
  private String itemName;
  private int quanitity;
  private int price; // BigDecimal
}


class Cart{
  private User user;
  
  List<CartItem> items = new ArrayList<>(); // Dictionary / HashMap
  Map<String, CartItem> items;
    

  
  public void addItem(String itemID, int quantity){
    items.add(item);
    totalPrice += item.getQuanitity() * item.getPrice();
  }
  
  public void removeItem(String itemID, int quantity){
    for(int i=0;i<items.size();i++){
      if(items[i]==item){ 
        items.remove(i);
      }
    }
    
    totalPrice -= item.getQuanitity() * item.getPrice();
  }
  
  public int getTotalPrice(){
    // total price calculation
    
    return totalPrice;
  }
  
  abstract boolean eligibleForFreeShipping();
  
}


abstract class Checkout{
   private Cart cart;
   private User user;
  
  public Checkout(Cart cart, User user){
    this.Cart = cart;
    this.User = user;
  }
  
  
  abstract boolean eligibleForFreeShipping();
   
  
}


class AmazonCheckout extends Checkout{
  @Override
  public boolean eligibleForFreeShipping(){
    return user.isPrimeMember() || (cart.getTotalPrice() >=25);
  }
}


class FreshCheckout extends Checkout{
  @Override
  public boolean eligibleForFreeShipping(){
    return user.isPrimeMember() || (cart.getTotalPrice() >=50);
  }
}

