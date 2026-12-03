class VendingMachine{
    VendingMachineState vendingMachineState;
    int coins;
    int quantity;

    public VendingMachine(){
        this.vendingMachineState = new SoldOutState();
        this.coins = 0;
        this.quantity = 0;
    }

    public void insertCoin(int coins){
        this.vendingMachineState = this.vendingMachineState.insertCoin(this, coins);
    }

    public void selectItem(){
        this.vendingMachineState = this.vendingMachineState.selectItem(this);
    }

    public void dispense(){
        this.vendingMachineState = this.vendingMachineState.dispense(this);
    }

    public void returnCoins(int coins){
        this.vendingMachineState = this.vendingMachineState.returnCoins(this, coins);
    }

    public void refillMachine(int quantity){
        this.vendingMachineState = this.vendingMachineState.refillMachine(this, quantity);
    }
}

abstract class VendingMachineState{
    public abstract VendingMachineState insertCoin(VendingMachine vendingMachine, int coins);
    public abstract VendingMachineState selectItem(VendingMachine vendingMachine);
    public abstract VendingMachineState dispense(VendingMachine vendingMachine);
    public abstract VendingMachineState returnCoins(VendingMachine vendingMachine, int coins);
    public abstract VendingMachineState refillMachine(VendingMachine vendingMachine, int quantity);
}

class NoCoinState extends VendingMachineState{
    public VendingMachineState insertCoin(VendingMachine vendingMachine, int coins){
        vendingMachine.coins += coins;
        System.out.println("Coin inserted. Moving to selecting item state");
        return new HasCoinState();
    }

    public VendingMachineState selectItem(VendingMachine vendingMachine){
        System.out.println("Cannot select item as there are no coins in the machine");
        return new NoCoinState();
    }

    public VendingMachineState dispense(VendingMachine vendingMachine){
        System.out.println("Cannot dispense item as there are no coins in the machine");
        return new NoCoinState();
    }

    public VendingMachineState returnCoins(VendingMachine vendingMachine, int coins){
        System.out.println("Cannot return coins as there are no coins in the machine");
        return new NoCoinState();
    }

    public VendingMachineState refillMachine(VendingMachine vendingMachine, int quantity){
        if(quantity <= 0){
            System.out.println("Why refilling with non-positive quantity?");
            return new NoCoinState();
        }

        vendingMachine.quantity += quantity;
        System.out.println("Machine refilled with " + quantity + " units");
        return new NoCoinState();
    }
}

class HasCoinState extends VendingMachineState{
    public VendingMachineState insertCoin(VendingMachine vendingMachine, int coins){
        vendingMachine.coins += coins;
        System.out.println(coins + " coins inserted");
        return new HasCoinState();
    }

    public VendingMachineState selectItem(VendingMachine vendingMachine){
        if(vendingMachine.coins != 20){
            System.out.println("20 coins need to be inserted");
            return new HasCoinState();
        }

        System.out.println("20 coins inserted. Dispensing item");
        return new DispenseState();
    }

    public VendingMachineState dispense(VendingMachine vendingMachine){
        System.out.println("Put required coins or select item first");
        return new HasCoinState();
    }

    public VendingMachineState returnCoins(VendingMachine vendingMachine, int coins){
        if(coins >= vendingMachine.coins){
            vendingMachine.coins -= Math.min(coins, vendingMachine.coins);
            System.out.println("Too many coins requested. Returning only " + vendingMachine.coins + " coins");
            return new NoCoinState();
        }
        
        vendingMachine.coins -= coins;
        System.out.println(coins + " coins returned");
        return new HasCoinState();
    }

    public VendingMachineState refillMachine(VendingMachine vendingMachine, int quantity){
        if(quantity <= 0){
            System.out.println("Why refilling with non-positive quantity?");
            return new HasCoinState();
        }

        System.out.println("Machine refilled with " + quantity + " units");
        vendingMachine.quantity += quantity;
        return new HasCoinState();
    }
}

class DispenseState extends VendingMachineState{
    public VendingMachineState insertCoin(VendingMachine vendingMachine, int coins){
        System.out.println("Machine is dispensing currently. Do not insert coins");
        return new DispenseState();
    }

    public VendingMachineState selectItem(VendingMachine vendingMachine){
        System.out.println("Cannot select items while in dispensing state");
        return new DispenseState();
    }

    public VendingMachineState dispense(VendingMachine vendingMachine){
        if(vendingMachine.quantity == 1){
            vendingMachine.quantity --;
            vendingMachine.coins = 0;
            System.out.println("Item dispensed");
            return new SoldOutState();
        }

        vendingMachine.quantity --;
        vendingMachine.coins = 0;
        System.out.println("Item dispensed");
        return new NoCoinState();
    }

    public VendingMachineState returnCoins(VendingMachine vendingMachine, int coins){
        System.out.println("Cannot return coins while in dispensing state");
        return new DispenseState();
    }

    public VendingMachineState refillMachine(VendingMachine vendingMachine, int quantity){
        System.out.println("Cannot refill machine while in dispensing state");
        return new DispenseState();
    }
}

class SoldOutState extends VendingMachineState{
    public VendingMachineState insertCoin(VendingMachine vendingMachine, int coins){
        System.out.println("Machine is sold out");
        return new SoldOutState();
    }

    public VendingMachineState selectItem(VendingMachine vendingMachine){
        System.out.println("Machine is sold out");
        return new SoldOutState();
    }

    public VendingMachineState dispense(VendingMachine vendingMachine){
        System.out.println("Machine is sold out");
        return new SoldOutState();
    }

    public VendingMachineState returnCoins(VendingMachine vendingMachine, int coins){
        System.out.println("Machine is sold out. You did not select anything");
        return new SoldOutState();
    }

    public VendingMachineState refillMachine(VendingMachine vendingMachine, int quantity){
        if(quantity <= 0){
            System.out.println("Why refilling with non-positive quantity?");
            return new SoldOutState();
        }

        vendingMachine.quantity += quantity;
        System.out.println("Vending machine refilled with " + quantity + " units");
        return new NoCoinState();
    }
}
