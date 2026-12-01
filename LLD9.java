import java.util.*;

enum SplitType{
    EQUAL,
    EXACT,
    PERCENTAGE
}

abstract class Observer{
    public abstract void update(String message);
}

class User extends Observer{
    static int nextUserID = 1;
    String userID;
    String name;
    String email;
    HashMap<String, Double> balances;

    public User(String name, String email){
        this.userID = Integer.toString(nextUserID ++);
        this.name = name;
        this.email = email;
        this.balances = new HashMap<>();
    }

    public void update(String message){
        System.out.println(message);
    }

    public void updateBalance(String otherUserID, double amount){
        this.balances.put(otherUserID, this.balances.getOrDefault(otherUserID, 0.0) + amount);
    }

    public double getTotalOwed(){
        double total = 0.0;

        for(String otherUserID: balances.keySet()){
            if(balances.get(otherUserID) > 0.0){
                total += balances.get(otherUserID);
            }
        }

        return total;
    }

    public double getTotalOwing(){
        double total = 0.0;

        for(String otherUserID: balances.keySet()){
            if(balances.get(otherUserID) < 0.0){
                total += balances.get(otherUserID);
            }
        }

        return Math.abs(total);
    }
}

class Split{
    String userID;
    double amount;

    public Split(String userID, double amount){
        this.userID = userID;
        this.amount = amount;
    }
}

class Expense{
    static int nextExpenseID = 1;
    String expenseID;
    String description;
    double totalAmount;
    String paidByUserID;
    ArrayList<Split> splits;
    String groupID;

    public Expense(String description, double totalAmount, String paidByUserID, ArrayList<Split> splits, String groupID){
        this.expenseID = Integer.toString(nextExpenseID ++);
        this.description = description;
        this.totalAmount = totalAmount;
        this.paidByUserID = paidByUserID;
        this.splits = splits;
        this.groupID = groupID;
    }
}

abstract class SplitStrategy{
    public abstract ArrayList<Split> calculateSplit(double totalAmount, ArrayList<String> userIDs, ArrayList<Double> values);
}

class EqualSplit extends SplitStrategy{
    public ArrayList<Split> calculateSplit(double totalAmount, ArrayList<String> userIDs, ArrayList<Double> values){
        ArrayList<Split> splits = new ArrayList<>();
        double share = totalAmount / userIDs.size();

        for(String userID: userIDs){
            splits.add(new Split(userID, share));
        }

        return splits;
    }
}

class ExactSplit extends SplitStrategy{
    public ArrayList<Split> calculateSplit(double totalAmount, ArrayList<String> userIDs, ArrayList<Double> values){
        ArrayList<Split> splits = new ArrayList<>();

        for(int i = 0; i < userIDs.size(); i ++){
            splits.add(new Split(userIDs.get(i), values.get(i)));
        }

        return splits;
    }
}

class PercentageSplit extends SplitStrategy{
    public ArrayList<Split> calculateSplit(double totalAmount, ArrayList<String> userIDs, ArrayList<Double> values){
        ArrayList<Split> splits = new ArrayList<>();

        for(int i = 0; i < userIDs.size(); i ++){
            splits.add(new Split(userIDs.get(i), totalAmount * (values.get(i) / 100)));
        }

        return splits;
    }
}

class SplitFactory{
    public static SplitStrategy getSplitStrategy(SplitType splitType){
        if(splitType.equals(SplitType.EQUAL)){
            return new EqualSplit();
        }

        else if(splitType.equals(SplitType.EXACT)){
            return new ExactSplit();
        }

        else if(splitType.equals(SplitType.PERCENTAGE)){
            return new PercentageSplit();
        }

        throw new RuntimeException("Invalid strategy type");
    }
}

class Group{
    static int nextGroupID = 1;
    String groupID;
    String name;
    ArrayList<User> members;
    HashMap<String, Expense> groupExpenses;
    HashMap<String, HashMap<String, Double>> groupBalances;

    public Group(String name){
        this.name = name;
        this.groupID = Integer.toString(nextGroupID ++);
        this.members = new ArrayList<>();
        this.groupExpenses = new HashMap<>();
        this.groupBalances = new HashMap<>();
    }

    public void addMember(User user){
        if(isMember(user.userID)){
            throw new RuntimeException("User is already part of the group");
        }

        this.members.add(user);
        this.groupBalances.put(user.userID, new HashMap<>());
    }

    public void removeMember(String userID){
        if(!isMember(userID)){
            throw new RuntimeException("User is not part of group");
        }

        if(!canUserLeaveGroup(userID)){
            throw new RuntimeException("User cannot be removed because he owes money");
        }

        for(User user: this.members){
            if(user.userID.equals(userID)){
                this.members.remove(user);
                this.groupBalances.remove(userID);
                break;
            }
        }

        for(User user: this.members){
            this.groupBalances.get(user.userID).remove(userID);
            break;
        }
    }

    public void notifyMembers(String message){
        for(User user: this.members){
            user.update(message);
        }
    }

    public boolean isMember(String userID){
       return this.groupBalances.containsKey(userID);
    }

    public void updateGroupBalance(String from, String to, double amount){
        if(!isMember(to) || !isMember(from)){
            throw new RuntimeException("Sender or receiver is not part of the group");
        }

        this.groupBalances.get(from).put(to, this.groupBalances.get(from).getOrDefault(to, 0.0) - amount);
        this.groupBalances.get(to).put(from, this.groupBalances.get(to).getOrDefault(from, 0.0) + amount);
    }

    public boolean canUserLeaveGroup(String userID){
        if(!isMember(userID)){
            throw new RuntimeException("User is not part of the group");
        }

        for(double owedAmount: groupBalances.get(userID).values()){
            if(owedAmount != 0.0){
                return false;
            }
        }

        return true;
    }

    public HashMap<String, Double> getUserBalances(String userID){
        if(!isMember(userID)){
            throw new RuntimeException("User is not part of the group");
        }

        return groupBalances.get(userID);
    }

    public void addExpense(String description, double amount, String paidBy, ArrayList<String> users, SplitType splitType, ArrayList<Double> splitValues){
        if(!isMember(paidBy)){
            throw new RuntimeException("User is not part of the group");
        }

        ArrayList<Split> splits = SplitFactory.getSplitStrategy(splitType).calculateSplit(amount, users, splitValues);
        Expense expense = new Expense(description, amount, paidBy, splits, groupID);

        this.groupExpenses.put(expense.expenseID, expense);

        for(String user: users){
            if(user.equals(paidBy)){
                continue;
            }

            this.groupBalances.get(paidBy).put(user, this.groupBalances.get(paidBy).getOrDefault(user, 0.0) + amount);
        }
    }

    public void settlePayment(String from, String to, double amount){
        updateGroupBalance(from, to, amount);
        notifyMembers("User " + from + " has paid " + amount + " rupees " + " to " + to);
    }

    public HashMap<String, HashMap<String, Double>> showGroupBalances(){
        return groupBalances;
    }

    public User getUserByUserID(String userID){
        for(User user: this.members){
            if(user.userID.equals(userID)){
                return user;
            }
        }

        throw new RuntimeException("User is not a part of this group");
    }
}

class Splitwise{
    HashMap<String, User> users;
    HashMap<String, Group> groups;
    HashMap<String, Expense> expenses;
    private static Splitwise instance;

    private Splitwise(){
        this.users = new HashMap<>();
        this.groups = new HashMap<>();
        this.expenses = new HashMap<>();
    }

    private static synchronized Splitwise getInstance(){
        if(instance == null){
            instance = new Splitwise();
        }

        return instance;
    }

    public void createUser(String name, String email){
        User user = new User(name, email);
        this.users.put(name, user);
    }

    public User getUser(String userID){
        if(!this.users.containsKey(userID)){
            throw new RuntimeException("User does not exist");
        }

        return this.users.get(userID);
    }

    public void createGroup(String groupName){
        Group group = new Group(groupName);
        this.groups.put(groupName, group);
    }

    public Group getGroup(String groupID){
        if(!this.groups.containsKey(groupID)){
            throw new RuntimeException("Group does not exist");
        }

        return this.groups.get(groupID);
    }

    public void addUserToGroup(String userID, String groupID){
        if(!this.users.containsKey(userID) || !this.groups.containsKey(groupID)){
            throw new RuntimeException("User or group does not exist");
        }

        this.groups.get(groupID).addMember(this.users.get(userID));
    }

    public void removeUserFromGroup(String userID, String groupID){
        if(!this.users.containsKey(userID) || !this.groups.containsKey(groupID)){
            throw new RuntimeException("User or group does not exist");
        }

        this.groups.get(groupID).removeMember(userID);
    }

    public void addExpenseToGroup(String groupID, String description, double amount, String paidBy, ArrayList<String> users, SplitType splitType, ArrayList<Double> splitValues){
        if(!this.users.containsKey(paidBy) || !this.groups.containsKey(groupID)){
            throw new RuntimeException("User or group does not exist");
        }

        this.groups.get(groupID).addExpense(description, amount, paidBy, users, splitType, splitValues);
    }

    public void settlePaymentInGroup(String groupID, String from, String to, double amount){
        if(!this.users.containsKey(from) || !this.groups.containsKey(groupID) || !this.groups.containsKey(to)){
            throw new RuntimeException("User or group does not exist");
        }

        this.groups.get(groupID).settlePayment(from, to, amount);
    }

    public void addIndividualExpense(String description, double amount, String paidBy, String paidTo, SplitType splitType, ArrayList<Double> splitValues){
        if(!this.users.containsKey(paidBy) || !this.users.containsKey(paidBy)){
            throw new RuntimeException("User or group does not exist");
        }

        this.users.get(paidBy).updateBalance(paidTo, amount);
        this.users.get(paidTo).updateBalance(paidBy, -amount);
    }

    public double showUserBalance(String userID){
        if(!this.users.containsKey(userID)){
            throw new RuntimeException("User or group does not exist");
        }

        return this.users.get(userID).getTotalOwed() - this.users.get(userID).getTotalOwing();
    }

    public HashMap<String, HashMap<String, Double>> showGroupBalances(String groupID){
        if(!this.groups.containsKey(groupID)){
            throw new RuntimeException("User or group does not exist");
        }

        return this.groups.get(groupID).showGroupBalances();
    }
}