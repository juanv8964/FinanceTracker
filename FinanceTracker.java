import java.util.Scanner;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.InputMismatchException;
public class FinanceTracker {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        ArrayList<FinanceEntry> finances = new ArrayList<>();
        double total = 0;
        double income = 0;
        boolean incomeSet = false;
        boolean expensesSet = false;
        boolean totalReturned = false;
        boolean running = true;
        Double savingsGoal = null;
        File expensesFile = new File("expenses.txt");
        if (expensesFile.exists()) {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(expensesFile));
                String line;
                while ((line = reader.readLine()) != null ) {
                if(line.startsWith("EXPENSE=")) {
                    String data = line.substring(8);
                    String[] parts = data.split(",");
                    String name = parts[0];
                    double cost = Double.parseDouble(parts[1]);
                    finances.add(new FinanceEntry(name, cost));
                }
                else if (line.startsWith("INCOME=")){
                    income = Double.parseDouble(line.substring(7));
                    incomeSet = true;
                }
                else if(line.startsWith("SAVINGS=")){
                    savingsGoal = Double.parseDouble(line.substring(8));
                }
                }
            } catch (Exception e) {
                // TODO: handle exception
            }
        }
        while (running) {
        System.out.println("Welcome to my expense tracker app");
        System.out.println("1) Set monthly income");
        System.out.println("2) Add your expenses");
        System.out.println("3) View expenses");
        System.out.println("4) View totals");
        System.out.println("5) Savings goal check");
        System.out.println("6) Save your expenses");
        System.out.println("7) Exit");
        System.out.print("Choose an option >>> ");
        int choice = input.nextInt();
            switch (choice) {
                case 1:
                    income = getIncome(input);
                    incomeSet = true;
                    break;
                case 2:
                    addFinances(input, finances);
                    expensesSet = true;
                    break;
                case 3:
                    if(incomeSet == false){
                        System.out.println("Please choose option 1 to set your income");
                        break;
                    }
                    if(expensesSet == false){
                        System.out.println("Please add your expenses in option 2");
                        break;
                    }
                    printFinances(finances, income);
                    break;
                case 4:
                    if(incomeSet == false){
                    System.out.println("Please choose option 1 to set your income");
                    break;
                    }
                    if(expensesSet == false){
                        System.out.println("Please add your expenses in option 2");
                        break;
                    }
                    total = calculateTotal(finances);
                    totalReturned = true;
                    balanceTotal(total, income);
                    break;
                case 5:
                    if(incomeSet == false){
                        System.out.println("Please choose option 1 to set your income");
                        break;
                    }
                    if(expensesSet == false){
                        System.out.println("Please add your expenses in option 2");
                        break;
                    }
                    if(totalReturned == false){
                        System.out.println("Please view your total");
                        break;
                    }
                    double totalOfEverything = income - total;
                    savingsGoal = savingsHandler(input, totalOfEverything);
                    break;
                case 6:
                    if(!expensesSet && !incomeSet && savingsGoal == null)
                    {
                        System.out.println("Nothing to save yet. please enter income, expenses, or savings goals first");
                    }
                    try(BufferedWriter writer = new BufferedWriter(new FileWriter("expenses.txt", true))) {
                        if (incomeSet) {
                            writer.write("INCOME-" + income);
                            writer.newLine();
                        }
                        if(expensesSet){
                            for (FinanceEntry entry : finances){
                        writer.write("EXPENSE-" + entry.getName() + " $" + entry.getCost() + "\n");
                        }
                        if (savingsGoal != null) {
                            writer.write("SAVINGS-" + savingsGoal);
                            writer.newLine();
                        }
                        }
                        System.out.println("---------------------------\n");
                        System.out.println("Saved successfully.");
                        
                    } catch (IOException e) {
                        System.out.println("Error saving.");
                    }
                case 7:
                    running = false;
                    System.out.println("Goodbye");
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
        
    }
    public static double getIncome(Scanner input){
        System.out.print("Enter your monthly income: " );
        return input.nextDouble();
    }
    public static void addFinances(Scanner input, ArrayList<FinanceEntry> finances)
    {
        char continuing = 'y';
        while(continuing == 'y'){
                try {  
        System.out.print("Enter the name of your expense >>> ");
        String name = input.next();
        System.out.print("Enter the monthly cost of your expense >>> ");
        double cost = input.nextDouble();
        finances.add(new FinanceEntry(name,cost));
        System.out.print("Do you want to continue ? y/n >>> ");
        continuing = input.next().toLowerCase().charAt(0);
                }
        catch (InputMismatchException e) {
                    System.out.println("Wrong entry. try again");
                    input.nextLine();
                    continue;
                }
        }
    }
    public static void printFinances(ArrayList<FinanceEntry> finances, double income)
    {
        System.out.println("Your monthly income: $" + income);
        System.out.println("---------------------------------");
        System.out.println("These are all your monthly expenses: ");
        for(int i = 0; i < finances.size(); i++){
            FinanceEntry entry = finances.get(i);
            System.out.println(entry.getName() + " >>> $" + entry.getCost());
            System.out.println("---------------------------------");
        }
    }
    public static double calculateTotal(ArrayList<FinanceEntry> finances)
    {
        double total = 0;
        for (FinanceEntry entry : finances){
            total += entry.getCost();  
    }
    System.out.println("Total: $"  + total);
    return total;
}
    public static void balanceTotal(double total, double income)
    {
        if(income < total ){
            System.out.println("You are over your budget by $" + (total - income));
        }
        else{
            System.out.println("Remaining balance: $" + (income - total));
        }
    }
    public static Double savingsHandler(Scanner input, double totalOfEverything)
    {
        double savings = 0;
        char goals = 'y';
        System.out.println("Do you have a savings goal? y/n");
        goals = input.next().charAt(0);
        if (goals != 'y')
        {
            return null;
        }
            System.out.print("Enter how much you wanna save monthly >>> ");
            savings = input.nextDouble();
        if (totalOfEverything == savings){
            System.out.println("You have met your monthly savings goal of $" + savings);
        }
        else if(totalOfEverything > savings){
            System.out.println("You have surpassed your monthly savings goal of $" + savings + " Your total money saved was $" + (totalOfEverything));
        }
        else {
            System.out.println("You missed your savings goal by $" + (savings - totalOfEverything));
        }
        return savings;

    }
}
