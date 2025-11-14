package com.mycompany.budgetapp.service;


public class BudgetItem {
    private String name;
    private float amount;
    private String date;


    public BudgetItem() {
        this.name = "";
        this.amount = 0f;
        this.date = "";
    }


    public BudgetItem(String name, float amount, String date) {
        this.name = name;
        this.amount = amount;

        this.date = date == null ? "" : date;
    }


    public BudgetItem(String name, float amount) {
        this(name, amount, "");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date == null ? "" : date;

    }

    @Override
    public String toString() {
        return name + " | $" + amount + " | " + (date == null ? "" : date);
    }
}
