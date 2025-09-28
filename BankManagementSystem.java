import java.io.*;
import java.util.*;

abstract class BankAccount{
    
    private Integer accountId;
    private String holderName;
    private double balance;
    
    public BankAccount(Integer accountId,String holderName,double balance){
        this.accountId = accountId;
        this.holderName = holderName;
        this.balance = balance;
    }
    
    //getters 
    public Integer getAccountId(){
        return accountId;
    }
    
    public String getHolderName(){
        return holderName;
    }
    
    public double getBalance(){
        return balance;
    }
    
    public void deposit(double amount){
        if (amount <= 0){
            throw new IllegalArgumentException("Deposit must be positive");
        }
        
        balance += amount;
        System.out.println("Deposited:" + amount + ", New Balance: " + balance);
    }
    
    public abstract void withdraw(double amount) throws Exception;
    
    protected void reduceBalance(double amount){
        balance -= amount;
    }
    
    @Override
    public String toString(){
        return "AccountId: " + accountId + ", Holder: " + holderName + ", Balance:" + balance;
    }
}

class InsufficientBalanceException extends Exception {
    InsufficientBalanceException(String message){
        super(message);
    }
}

class SavingAccount extends BankAccount{
    
    private static final double MIN_BALANCE = 500.0;
    
    public SavingAccount(Integer accountId, String holderName,double balance){
        super(accountId,holderName,balance);
    }
    
    @Override
    public void withdraw(double amount) throws InsufficientBalanceException{
        
        if (amount <= 0){
            throw new IllegalArgumentException("Withdraw amount must be positive!");
        }
        
        if (getBalance() - amount < MIN_BALANCE){
            throw new InsufficientBalanceException(
                "Cannot withdraw" + amount + ". Minimum balance of "+ MIN_BALANCE + "must be maintained"
            );
        }
        
        reduceBalance(amount);
        System.out.println("Withdraw :" + amount + ", New Balance:" + getBalance());
    }
    
    public void deposit(String amountStr){
        double amount = 0;
        
        try{
            
            amount = Double.parseDouble(amountStr.trim());
            
        } catch(NumberFormatException e){
            
            System.out.println("Invalid amount");
            return;
        }
        
        deposit(amount);
    }
}

class CurrentAccount extends BankAccount{
    
    private static final double OVERDRAFT_LIMIT = 1000.0;
    
    public CurrentAccount(Integer accountId,String holderName,double balance){
        super(accountId,holderName,balance);
    }
    
    @Override
    public void withdraw(double amount) throws InsufficientBalanceException{
        if (amount <= 0){
            throw new IllegalArgumentException("Withdraw amount must be positive");
        }
        
        if (getBalance() - amount < -OVERDRAFT_LIMIT){
            throw new InsufficientBalanceException(
                "Cannot withdraw" + amount + ". Overdraft limit of " + OVERDRAFT_LIMIT + " exceeded."
            );
        }
        
        reduceBalance(amount);
        System.out.println("Withdrawn : " + amount + ", New Balance: " + getBalance());
    }
    
    public void deposit(String amountStr){
        double amount = 0;
        try{
            amount = Double.parseDouble(amountStr.trim());
        } catch (NumberFormatException e){
            System.out.println("Invalid deposit amount: " + amountStr);
            return;
        }
        
        deposit(amount);
    }
}

class AccountManager{
    
    private Map<Integer, BankAccount> accounts = new HashMap<>();
    private List<String> transactions = new ArrayList<>();
    
    public void addAccount(BankAccount account){
        accounts.put(account.getAccountId(),account);
        System.out.println("Account created:" + account);
    }
    
    public void deposit(Integer accountId,double amount){
        
        //get the account 
        BankAccount account = accounts.get(accountId);
        
        if (account != null){
            account.deposit(amount);
            logTransaction("Deposited " + amount + " into" + accountId);
        } else{
            System.out.println("Account not found!");
        }
    }
    
    public void transfer(Integer fromId,Integer toId,double amount){
        
        BankAccount fromAcc = accounts.get(fromId);
        BankAccount toAcc = accounts.get(toId);
        
        if (fromAcc != null && toAcc != null){
            try{
                
                fromAcc.withdraw(amount);
                toAcc.deposit(amount);
            }
            catch(Exception e){
                System.out.println("Transfer failed: " + e.getMessage());
            }
        }else{
            System.out.println("One of the accounts not found");
        }
    }
    
    private void logTransaction(String detail){
        transactions.add(detail);
    }
    
    public void saveTransactionsToFile(String filename){
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(filename))){
            
            for(String t : transactions){
                writer.write(t);
                writer.newLine();
            }
            
        }catch(IOException e){
            System.out.println("Error saving transactions : " + e.getMessage());
        }
    }
    
    public void printTransaction(){
        System.out.println("Transaction history: ");
        Iterator<String> iterator = transactions.iterator();
        while(iterator.hasNext()){
            System.out.println(iterator.next());
        }
    }
}


public class BankManagementSystem
{
	public static void main(String[] args) {
		
		 AccountManager manager = new AccountManager();
		 
		 SavingAccount sa1 = new SavingAccount(101, "Alice", 1000.0);
        CurrentAccount ca1 = new CurrentAccount(201, "Bob", 500.0);
        
        manager.addAccount(sa1);
        manager.addAccount(ca1);
        
        manager.deposit(101, 200.0);
		manager.deposit(201, 300.0);
		
		sa1.deposit("-50");
	    ca1.deposit("abc");	
	    
	    try {
            sa1.withdraw(600.0); // Valid withdrawal, balance 1200-600 = 600
            sa1.withdraw(200.0); // Invalid: would go below min balance 500
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        
        try {
            ca1.withdraw(1700.0); // Invalid: exceeds overdraft
            ca1.withdraw(1000.0); // Valid: 800 - 1000 = -200 (within overdraft)
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n--- Transfer Tests ---");
        // Valid transfer
        manager.transfer(101, 201, 100.0); // Alice -> Bob: 600-100=500,  -200+100=-100

        // Invalid transfer: exceeds overdraft
        manager.transfer(101, 201, 1000.0);

        System.out.println("\n--- Transaction History ---");
        manager.printTransaction();

        System.out.println("\n--- Saving transactions to file ---");
        manager.saveTransactionsToFile("transactions.txt");
	}
}