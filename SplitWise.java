/*
Design for Payment tracking app like Splitwise
Prioritized Requirements

Users can add expenses.
Users can edit expenses.
Also, users can settle expenses.
Allow users to make groups and add, edit and settle expenses in the group.


*/
/*
a needs to pay b 100,
b needs to pay c 200,
a needs to pay c 200,

a:-
youOwe: b,100  c,200
owesYou:

b:-
youOwe: c,200
owesYou: a,100

c:-
youOwe: 
owesYou: b,200 a,200

*/
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

class User {
    private final String id;
    private final String name;
    private final Map<String, BigDecimal> youOwe = new HashMap<>();
    private final Map<String, BigDecimal> owesYou = new HashMap<>();

    public User(String id, String name){
        this.id = id;
        this.name = name;
    }

    public String getId()   { return id; }
    public String getName() { return name; }

    public void updateYouOwe(String name, BigDecimal amount){
        youOwe.merge(name, amount, BigDecimal::add);
    }

    public void updateOwesYou(String name, BigDecimal amount){
        owesYou.merge(name, amount, BigDecimal::add);
    }
}

interface SplitType {
    void split(BigDecimal price, User paidUser, List<User> users);
}

class EqualSplit implements SplitType {
    @Override
    public void split(BigDecimal price, User paidUser, List<User> users){
        if (users == null || users.isEmpty()) return;

        BigDecimal share = price.divide(
                BigDecimal.valueOf(users.size()),
                2, RoundingMode.HALF_UP
        );

        for (User u : users) {
            if (u.getName().equals(paidUser.getName())) continue; // skip payer
            u.updateYouOwe(paidUser.getName(), share);
            paidUser.updateOwesYou(u.getName(), share);
        }
    }
}

class Expense {
    private BigDecimal price;
    private boolean settled;
    private final SplitType type;
    private final User paidUser;

    public Expense(BigDecimal price, SplitType type, User paidUser){
        this.price = price;
        this.type = type;
        this.paidUser = paidUser;
    }

    public void updatePrice(BigDecimal updatedPrice){
        this.price = updatedPrice;
    }

    public BigDecimal getPrice(){
        return price;
    }

    public User getPaidUser(){
        return paidUser;
    }

    public SplitType getType() { return type; }

    public boolean isSettled() { return settled; }
    public void setSettled(boolean settled) { this.settled = settled; }
}

class SplitGroup {
    private final List<User> users;
    private final List<Expense> expenses;

    public SplitGroup(){
        this.users = new ArrayList<>();
        this.expenses = new ArrayList<>();
    }

    public void addUser(User user){
        this.users.add(user);
    }

    public void addExpense(Expense expense){
        this.expenses.add(expense);
        splitExpense(expense);
    }

    private void splitExpense(Expense e){
        e.getType().split(e.getPrice(), e.getPaidUser(), users);
    }
}


