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
        return new HasCoinState();
    }

    public VendingMachineState selectItem(VendingMachine vendingMachine){
        return new NoCoinState();
    }

    public VendingMachineState dispense(VendingMachine vendingMachine){
        return new NoCoinState();
    }

    public VendingMachineState returnCoins(VendingMachine vendingMachine, int coins){
        return new NoCoinState();
    }

    public VendingMachineState refillMachine(VendingMachine vendingMachine, int quantity){
        vendingMachine.quantity += quantity;
        return new NoCoinState();
    }
}

class HasCoinState extends VendingMachineState{
    public VendingMachineState insertCoin(VendingMachine vendingMachine, int coins){
        vendingMachine.coins += coins;
        return new HasCoinState();
    }

    public VendingMachineState selectItem(VendingMachine vendingMachine){
        if(vendingMachine.coins != 20){
            return new HasCoinState();
        }

        return new DispenseState();
    }

    public VendingMachineState dispense(VendingMachine vendingMachine){
        return new HasCoinState();
    }

    public VendingMachineState returnCoins(VendingMachine vendingMachine, int coins){
        if(coins >= vendingMachine.coins){
            vendingMachine.coins -= Math.min(coins, vendingMachine.coins);
            return new NoCoinState();
        }


        vendingMachine.coins -= coins;
        return new HasCoinState();
    }

    public VendingMachineState refillMachine(VendingMachine vendingMachine, int quantity){
        return new HasCoinState();
    }
}

class DispenseState extends VendingMachineState{
    public VendingMachineState insertCoin(VendingMachine vendingMachine, int coins){
        return new DispenseState();
    }

    public VendingMachineState selectItem(VendingMachine vendingMachine){
        return new DispenseState();
    }

    public VendingMachineState dispense(VendingMachine vendingMachine){
        if(vendingMachine.quantity == 1){
            vendingMachine.quantity --;
            vendingMachine.coins = 0;
            return new SoldOutState();
        }

        vendingMachine.quantity --;
        vendingMachine.coins = 0;
        return new NoCoinState();
    }

    public VendingMachineState returnCoins(VendingMachine vendingMachine, int coins){
        return new DispenseState();
    }

    public VendingMachineState refillMachine(VendingMachine vendingMachine, int quantity){
        return new DispenseState();
    }
}

class SoldOutState extends VendingMachineState{
    public VendingMachineState insertCoin(VendingMachine vendingMachine, int coins){
        return new SoldOutState();
    }

    public VendingMachineState selectItem(VendingMachine vendingMachine){
        return new SoldOutState();
    }

    public VendingMachineState dispense(VendingMachine vendingMachine){
        return new SoldOutState();
    }

    public VendingMachineState returnCoins(VendingMachine vendingMachine, int coins){
        return new SoldOutState();
    }

    public VendingMachineState refillMachine(VendingMachine vendingMachine, int quantity){
        vendingMachine.quantity += quantity;
        return new NoCoinState();
    }
}
