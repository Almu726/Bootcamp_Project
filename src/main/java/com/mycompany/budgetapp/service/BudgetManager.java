package com.mycompany.budgetapp.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;



public class BudgetManager {

    private final DataStoreService datastore;
    private ArrayList<BudgetItem> items = new ArrayList<>();

    public BudgetManager(DequeDataStore dequeDataStore, DataStoreService datastore) {
        this.datastore = datastore;
        this.items = new ArrayList<>(datastore.loadItems());
    }


    public static void main(String[] args) {
        float incomeAfterTax = IncomeCalculation();
        System.out.println("\nYour budget income after tax is: " + incomeAfterTax);
        budgetRatio(incomeAfterTax);

        DequeDataStore datastore = new DequeDataStore();
        Scanner scanner = new Scanner(System.in);



        while (true) {
            System.out.println("\n--- Budget Manager Menu ---");
            System.out.println("1 - Add another item");
            System.out.println("2 - Remove an item");
            System.out.println("3 - Sort items");
            System.out.println("4 - Search items");
            System.out.println("5 - Save & Exit");
            System.out.print("Choose an option (1-5): ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addItemFlow(scanner, datastore);
                    break;
                case "2":
                    removeItemFlow(scanner, datastore);
                    break;
                case "3":
                    sortFlow(scanner, datastore);
                    break;
                case "4":
                    searchFlow(scanner, datastore);
                    break;
                case "5":

                    System.out.print("Would you like to sort before save? (y/n): ");
                    String s = scanner.nextLine().trim().toLowerCase();
                    if (s.equals("y") || s.equals("yes")) {
                        sortFlow(scanner, datastore);
                    }

                    System.out.print("Enter sort label to include in JSON (amount / name / date / none): ");
                    String sortedBy = scanner.nextLine().trim();
                    if (sortedBy.isEmpty()) sortedBy = "none";
                    datastore.saveToJson("budget.json", sortedBy);
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Unknown option. Pick 1-5.");
            }
        }
    }

    private static void addItemFlow(Scanner scanner, DequeDataStore datastore) {
        System.out.print("Enter item name/category: ");
        String name = scanner.nextLine().trim();

        float amount = 0f;
        while (true) {
            System.out.print("Enter amount (e.g., 12.50): ");
            String amtStr = scanner.nextLine().trim();
            try {
                amount = Float.parseFloat(amtStr);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Try again.");
            }
        }

        String date = null;
        while (true) {
            System.out.print("Enter date (YYYY-MM-DD): ");
            String dateStr = scanner.nextLine().trim();
            try {
                LocalDate.parse(dateStr);
                date = dateStr;
                break;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            }
        }

        BudgetItem item = new BudgetItem(name, amount, date);
        datastore.pushItem(item);
        System.out.println("Added: " + item);
    }

    private static void removeItemFlow(Scanner scanner, DequeDataStore datastore) {
        List<BudgetItem> list = datastore.getAllItems();
        if (list.isEmpty()) {
            System.out.println("No items to remove.");
            return;
        }

        System.out.println("Current items:");
        for (int i = 0; i < list.size(); i++) {
            System.out.println(i + " - " + list.get(i));
        }

        while (true) {
            System.out.print("Enter index of item to remove (or 'c' to cancel): ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("c")) {
                System.out.println("Cancel removal.");
                return;
            }
            try {
                int idx = Integer.parseInt(input);
                if (idx < 0 || idx >= list.size()) {
                    System.out.println("Index out of range.");
                    continue;
                }

                BudgetItem removed = list.remove(idx);

                while (datastore.pollItem() != null) {

                }
                for (BudgetItem it : list) {
                    datastore.pushItem(it);
                }
                System.out.println("Removed: " + removed);
                return;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer index.");
            }
        }
    }

    private static void sortFlow(Scanner scanner, DequeDataStore datastore) {
        System.out.println("Sort by:");
        System.out.println("1 - amount (ascending)");
        System.out.println("2 - category/name (A-Z)");
        System.out.println("3 - date (oldest-first)");
        System.out.print("Choose (1-3): ");
        String c = scanner.nextLine().trim();
        switch (c) {
            case "1":
                datastore.sortItems("amount");
                System.out.println("Sorted by amount.");
                break;
            case "2":
                datastore.sortItems("name");
                System.out.println("Sorted by name.");
                break;
            case "3":
                datastore.sortItems("date");
                System.out.println("Sorted by date.");
                break;
            default:
                System.out.println("Unknown choice. No sorting performed.");
        }


        List<BudgetItem> list = datastore.getAllItems();
        System.out.println("Items now:");
        for (int i = 0; i < list.size(); i++) {
            System.out.println(i + " - " + list.get(i));
        }
    }

    private static void searchFlow(Scanner scanner, DequeDataStore datastore) {
        System.out.println("Search options:");
        System.out.println("1 - Search by category/name (contains)");
        System.out.println("2 - Search by date range (inclusive)");
        System.out.print("Choose search type (1-2): ");
        String c = scanner.nextLine().trim();

        switch (c) {
            case "1":
                System.out.print("Enter category/name to search for: ");
                String q = scanner.nextLine().trim();
                List<BudgetItem> results = datastore.searchByCategory(q);
                if (results.isEmpty()) {
                    System.out.println("No items matched \"" + q + "\".");
                } else {
                    System.out.println("Found " + results.size() + " items:");
                    for (BudgetItem it : results) {
                        System.out.println("- " + it);
                    }
                }

                datastore.saveSearchResults("search_results.json", "category", q, results);
                break;

            case "2":
                String start, end;
                while (true) {
                    System.out.print("Enter start date (YYYY-MM-DD): ");
                    start = scanner.nextLine().trim();
                    try {
                        LocalDate.parse(start);
                        break;
                    } catch (DateTimeParseException e) {
                        System.out.println("Invalid date. Use YYYY-MM-DD.");
                    }
                }
                while (true) {
                    System.out.print("Enter end date (YYYY-MM-DD): ");
                    end = scanner.nextLine().trim();
                    try {
                        LocalDate.parse(end);
                        break;
                    } catch (DateTimeParseException e) {
                        System.out.println("Invalid date. Use YYYY-MM-DD.");
                    }
                }
                List<BudgetItem> dateResults = datastore.searchByDateRange(start, end);
                if (dateResults.isEmpty()) {
                    System.out.println("No items between " + start + " and " + end + ".");
                } else {
                    System.out.println("Found " + dateResults.size() + " items:");
                    for (BudgetItem it : dateResults) {
                        System.out.println("- " + it);
                    }
                }

                datastore.saveSearchResults("search_results.json", "date_range", start + " to " + end, dateResults);
                break;

            default:
                System.out.println("Unknown search option.");
        }
    }


    public static float IncomeCalculation() {
        Scanner scanner = new Scanner(System.in);
        float income = 0f;
        System.out.print("Enter your gross income (e.g., 2000.00): ");
        while (true) {
            String in = scanner.nextLine().trim();
            try {
                income = Float.parseFloat(in);
                break;
            } catch (NumberFormatException e) {
                System.out.print("Invalid number. Try again: ");
            }
        }
        float afterTax = income * 0.8f;
        return afterTax;
    }

    public static void budgetRatio(float incomeAfterTax) {
        float ratio_50 = incomeAfterTax / 2;
        float ratio_30 = (float) (incomeAfterTax * 0.3);
        float ratio_20 = (float) (incomeAfterTax * 0.2);

        System.out.println("\n---");
        System.out.println("You are recommended to split your budget into: " + ratio_50 + " | " + ratio_30 + " | " + ratio_20);
        System.out.println("Otherwise known as the 50/30/20 rule");
        System.out.println();
        System.out.println("The " + ratio_50 + " representing 50% aka the Needs. E.g rent, & food");
        System.out.println("The " + ratio_30 + " representing 30% aka the Wants. E.g Nights out");
        System.out.println("The " + ratio_20 + " representing 20% aka Savings.");
    }





    public BudgetManager(DataStoreService datastore) {
        this.datastore = datastore;
        this.items = new ArrayList<>(datastore.loadItems());
    }


    public void addItem(BudgetItem item) {
        items.add(item);
    }

    public List<BudgetItem> searchByCategory(String category) {
        return items.stream()
                .filter(i -> i.getName().equalsIgnoreCase(category))
                .toList();
    }

    public List<BudgetItem> searchByDateRange(String start, String end) {
        return items.stream()
                .filter(i -> i.getDate().compareTo(start) >= 0 &&
                        i.getDate().compareTo(end) <= 0)
                .toList();
    }

    public List<BudgetItem> getItems() {
        return items;
    }

    public List<BudgetItem> getAllItems() {
        return new ArrayList<>(items);
    }
}

