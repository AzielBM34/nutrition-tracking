import java.time.LocalDate;
import java.util.ArrayList;
public class Main {

    private static void printMenu() {
        IO.println("\n=== Nutrition Tracker ===");
        IO.println("1. Add food");
        IO.println("2. View Today");
        IO.println("3. Set Goals");
        IO.println("0. Exit");
    }

    private static void viewToday(DailyLog log, Goals goals) {
        LocalDate today = LocalDate.now();
        ArrayList<FoodEntry> todaysEntries = log.getEntriesFor(today);

        if (todaysEntries.isEmpty()) {
            IO.println("No food logged today.");
            return;
        }

        IO.println("\n--- Today's Foods ---");
        for (int i = 0; i < todaysEntries.size(); i++) {
            IO.println((i + 1) + ". " + todaysEntries.get(i).getName()
                    + " (" + todaysEntries.get(i).getCalories() + " cal)");
        }

        //Goals are null until user sets them, check before reading from goals object
        if (goals == null) {
            // No goals yet, so show plain totals instead of reading from a goals object that doesn't exist.
            IO.println("\n--- Totals ---");
            printTotal("Calories", log.totalFor(today, "calories"), "cal");
            printTotal("Protein", log.totalFor(today, "protein"), "g");
            printTotal("Carbs", log.totalFor(today, "carbs"), "g");
            printTotal("Fat", log.totalFor(today, "fat"), "g");
            printTotal("Sugar", log.totalFor(today, "sugar"), "g");
            printTotal("Sodium", log.totalFor(today, "sodium"), "mg");
            printTotal("Potassium", log.totalFor(today, "potassium"), "mg");
            IO.println("\nNo goals set yet. Choose 3 from the menu to set them.");
        } else {
            IO.println("\n--- Totals vs Goals ---");
            printNutrient("Calories", log.totalFor(today, "calories"), goals.getCalories(), "cal");
            printNutrient("Protein", log.totalFor(today, "protein"), goals.getProtein(), "g");
            printNutrient("Carbs", log.totalFor(today, "carbs"), goals.getCarbs(), "g");
            printNutrient("Fat", log.totalFor(today, "fat"), goals.getFat(), "g");
            printNutrient("Sugar", log.totalFor(today, "sugar"), goals.getSugar(), "g");
            printNutrient("Sodium", log.totalFor(today, "sodium"), goals.getSodiumMg(), "mg");
            printNutrient("Potassium", log.totalFor(today, "potassium"), goals.getPotassiumMg(),
                    "mg");
            printWarnings(log, goals, today);

        }
    }

    private static Goals setGoals() {
        double calories = readNonNegativeNumber("Calorie goal: ");
        double protein = readNonNegativeNumber("Protein goal (g): ");
        double carbs = readNonNegativeNumber("Carb goal (g): ");
        double fat = readNonNegativeNumber("Fat goal (g): ");
        double sugar = readNonNegativeNumber("Sugar goal (g): ");
        double sodiumMg = readNonNegativeNumber("Sodium goal (mg): ");
        double potassiumMg = readNonNegativeNumber("Potassium goal (mg): ");

        Goals goals = new Goals(calories, protein, carbs, fat, sugar, sodiumMg, potassiumMg);
        EntryStorage.saveGoals(goals);
        IO.println("Goals saved.");
        return goals;
    }

    private static void printTotal(String label, double total, String unit) {
        IO.println(label + ": " + String.format("%.1f", total) + " " + unit);
    }

    //One place formats every nutrient line, all seven stay consistent
    private static void printNutrient(String label, double total, double goal, String unit) {
        double remaining = goal - total;
        String status;
        if (remaining >= 0) {
            status = String.format("%.1f", remaining) + " left";
        } else {
            status = String.format("%.1f", -remaining) + " over";
        }
        IO.println(label + ": " + String.format("%.1f", total) + " / "
                + String.format("%.1f", goal) + " " + unit + " (" + status + ")");
    }

    //Warnings come after totals so numbers are read first and problems are easy to spot at bottom
    private static void printWarnings(DailyLog log, Goals goals, LocalDate today) {
        boolean anyOver = false;

        anyOver = warnIfOver("Calories", log.totalFor(today, "calories"), goals.getCalories(),
                "cal") || anyOver;
        anyOver = warnIfOver("Protein", log.totalFor(today, "protein"), goals.getProtein(),
                "g") || anyOver;
        anyOver = warnIfOver("Carbs", log.totalFor(today, "carbs"), goals.getCarbs(),
                "g") || anyOver;
        anyOver = warnIfOver("Fat", log.totalFor(today, "fat"), goals.getFat(), "g") || anyOver;
        anyOver = warnIfOver("Sugar", log.totalFor(today, "sugar"), goals.getSugar(),
                "g") || anyOver;
        anyOver = warnIfOver("Sodium", log.totalFor(today, "sodium"), goals.getSodiumMg(),
                "mg") || anyOver;
        anyOver = warnIfOver("Potassium", log.totalFor(today, "potassium"),
                goals.getPotassiumMg(), "mg") || anyOver;

        if (!anyOver) {
            IO.println("\nNo goals exceeded today.");
        }
    }

    //Returns true when it printed a warning, so the caller knows whether anything was over
    private static boolean warnIfOver(String label, double total, double goal, String unit) {
        if (total <= goal) {
            return false;
        }
        //Goal of 0 would divide by zero in the percentage, so report the amount instead
        if (goal == 0) {
            IO.println("WARNING: " + label + " is " + String.format("%.1f", total) + " " + unit + " with a goal of 0.");
        } else {
            double percent = total / goal * 100;
            IO.println("WARNING: " + label + " is at " + String.format("%.0f", percent) + "% of your goal ("
                    + String.format("%.1f", total - goal) + " " + unit + " over).");
        }
        return true;
    }

    public static void main(String[] args) {
        DailyLog log = new DailyLog();
        //Null means the user has never set goals, "remaining" display must handle
        Goals goals = EntryStorage.loadGoals();
        //Reload yesterdays and earlier entries so log survives closing the program
        ArrayList<FoodEntry> savedEntries = EntryStorage.loadEntries();
        for (int i = 0; i < savedEntries.size(); i++) {
            log.addEntry(savedEntries.get(i));
        }

        boolean namra = true;

        while (namra) {
            printMenu();

            //read whole line. Not parsing a number so when a letter is typed program doesnt crash
            String input = IO.readln().trim();

            if (input.equals("1")) {
                addFood(log);
            } else if (input.equals("0")) {
                namra = false;
            } else if (input.equals("2")) {
                viewToday(log, goals);
            } else if (input.equals("3")) {
                goals = setGoals();
            } else {
                IO.println("Invalid choice. Please enter a number from the menu.");
            }

        }
        IO.println("Goodbye!");
    }

    private static void addFood(DailyLog log) {
        //Ask for the name first, repeat until valid, blank name doesn't cost seven typed numbers.
        String name = IO.readln("Food name: ").trim();
        while (name.isEmpty()) {
            IO.println("Food name cannot be empty.");
            name = IO.readln("Food name: ").trim();
        }
        double calories = readNonNegativeNumber("Calories: ");
        double protein = readNonNegativeNumber("Protein (g): ");
        double carbs = readNonNegativeNumber("Carbs (g): ");
        double fat = readNonNegativeNumber("Fat (g): ");
        double sugar = readNonNegativeNumber("Sugar (g): ");
        double sodiumMg = readNonNegativeNumber("Sodium (mg): ");
        double potassiumMg = readNonNegativeNumber("Potassium (mg): ");

        //FoodEntry validates name, so menu can report problem
        try {
            FoodEntry entry = new FoodEntry(LocalDate.now(), name, calories, protein, carbs, fat,
                    sugar, sodiumMg, potassiumMg);
            log.addEntry(entry);
            EntryStorage.saveEntry(entry);
            IO.println("Added " + name.trim() + ".");
        } catch (IllegalArgumentException e) {
            IO.println("Invalid input: " + e.getMessage() + " Please try again.");
        }
    }

    //Keeps asking until user types a valid number, one typo doesn't throw away the whole entry
    private static double readNonNegativeNumber(String prompt) {
        while (true) {
            try {
                double value = Double.parseDouble(IO.readln(prompt).trim());
                if (value >= 0) {
                    return value;
                }
                IO.println("Value cannot be negative.");
            } catch (NumberFormatException e) {
                IO.println("Please enter a number.");
            }
        }
    }
}
