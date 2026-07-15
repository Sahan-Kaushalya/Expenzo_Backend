
package dto;

import java.io.Serializable;

public class CardData implements Serializable{
      
    private double  budget;
    private double  expenses;
    private double remaining;

    public CardData() {
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        this.budget = budget;
    }

    public double getExpenses() {
        return expenses;
    }

    public void setExpenses(double expenses) {
        this.expenses = expenses;
    }

    public double getRemaining() {
        return remaining;
    }

    public void setRemaining(double remaining) {
        this.remaining = remaining;
    }
    
    
}
