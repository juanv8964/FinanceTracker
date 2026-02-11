public class FinanceEntry
{
    private String name;
   private double cost;

public FinanceEntry(String name, double cost)
{
    if(cost < 0){
        System.out.println("A number cannot be negative");
        return;
    }
    this.name = name;
    this.cost = cost;
}
public String getName(){
    return name;
}
public double getCost(){
    return cost;
}   
}