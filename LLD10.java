class VendingMachine{
    VendingMachineState vendingMachineState;

    public VendingMachine(){
        this.vendingMachineState = new noCoinState();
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

    public void returnCoins(){
        this.vendingMachineState = this.vendingMachineState.returnCoins(this);
    }

    public void refillMachine(int quantity){
        this.vendingMachineState = this.vendingMachineState.refillMachine(this, quantity);
    }
}

abstract class VendingMachineState{
    public abstract VendingMachineState insertCoin(VendingMachine vendingMachine, int coins);
    public abstract VendingMachineState selectItem(VendingMachine vendingMachine);
    public abstract VendingMachineState dispense(VendingMachine vendingMachine);
    public abstract VendingMachineState returnCoins(VendingMachine vendingMachine);
    public abstract VendingMachineState refillMachine(VendingMachine vendingMachine, int quantity);
}