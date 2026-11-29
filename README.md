# Nutrition Tracker

A Java command-line tool for logging food and tracking calories, macros, sugar, sodium, and potassium against daily goals.

## The Problem

Most nutrition apps focus on calories and macros and don't track sodium, potassium, and sugar. Those three affect how you feel and look. I decided to creat a simple tool that logs food quickly and shows all seven nutrients against daily targets.

## How It Works

The menu in `Main` talks to `DailyLog` (today's entries and totals) and `Goals` (daily targets). `EntryStorage` saves and loads both as CSV files in `data/`.

![System diagram](docs/system-diagram.png)

## Tech Stack

- **Language:** Java (requires JDK 25 or newer, because the code uses `IO`)
- **Libraries:** none, standard library only
- **Tools:** IntelliJ IDEA, Git, GitHub
- **Data storage:** plain-text CSV files, created on first run and git-ignored
  - `data/entries.csv`: one line per food (`date,name,calories,protein,carbs,fat,sugar,sodium,potassium`)
  - `data/goals.csv`: one line of seven daily targets

## Setup

1. Install JDK 25 or newer and check it with `java -version`. If `javac` is not recognized, the JDK's `bin` folder is not on your PATH.
2. Clone and enter the repo:
   ```
   git clone https://github.com/AzielBM34/nutrition-tracking.git
   cd nutrition-tracking
   ```
3. Compile and run (from the project root, since file paths are relative):
   ```
   javac -d out src/*.java
   java -cp out Main
   ```
4. Optional, run the tests:
   ```
   javac -d out src/*.java tests/TestRunner.java
   java -cp out TestRunner
   ```

### Example

Input (menu choices and prompts):

```
3  -> set goals (e.g. sodium goal 1500)
1  -> add food: Soup, 200 cal, 10 g protein, 20 g carbs, 5 g fat, 3 g sugar, 800 mg sodium, 300 mg potassium
2  -> view today
```

Output:

```
--- Totals vs Goals ---
Calories: 200.0 / 1800.0 cal (1600.0 left)
Sugar: 3.0 / 40.0 g (37.0 left)
Sodium: 800.0 / 500.0 mg (300.0 over)
Potassium: 300.0 / 3500.0 mg (3200.0 left)
WARNING: Sodium is at 160% of your goal (300.0 mg over).
```

## Roadmap

- [x] Project skeleton
- [x] `FoodEntry` class with validation
- [x] Menu loop and add-food option
- [x] `DailyLog` and view-today option
- [x] Save and load entries (`data/entries.csv`)
- [x] `Goals` class and set-goals option
- [x] Show remaining vs goals
- [x] Edge cases and cleanup
- [x] Tests (`tests/TestRunner.java`)
- [x] Schedule feature: over-target warnings
- [ ] History by date
- [ ] Weekly averages
- [ ] Edit and delete entries

## Demo

Video walkthrough: https://www.youtube.com/watch?v=ImoqwSzOsl4
