package com.javarecipeparser;

import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;

public class Printer {

   // Εκτυπώνει τα στοιχεία της συνταγής, όπως τα υλικά, τα σκεύη και την εκτέλεση.
   public static void recipePrinter(RecipeParser parser, String execution, AtomicInteger totalTime, int people) {
      String green = "\033[0;32m";
      String yellow = "\033[0;33m";
      String reset = "\033[0m";
      System.out.println(green + "Διάλεξες να δεις την ανάλυση της συνταγής" + reset);
      // Δημιουργία και καθαρισμός της λίστας υλικών
      MakeCleanIngredientsList clean = new MakeCleanIngredientsList();
      Iterator<Ingredient> tempIterator = parser.getIngredientIterator();
      clean.cleanList(tempIterator);
      // Εκτύπωση καθαρισμένης λίστας υλικών
      Iterator<Ingredient> cleanIt = clean.getCleanIngredientIterator();
      System.out.println(yellow + "\nΥλικά: \n" + reset);
      printIngredients(cleanIt, people);
      // Δημιουργία και καθαρισμός της λίστας σκευών
      System.out.println(yellow + "\nΣκεύη: \n" + reset);
      MakeCleanUtencilsList uClean = new MakeCleanUtencilsList();
      Iterator<String> uTempIterator = parser.getUtencilsIterator();
      uClean.cleanList(uTempIterator);
      // Εκτύπωση καθαρισμένης λίστας σκευών
      Iterator<String> utencilsIterator = uClean.getCleanUtencilsIterator();
      while (utencilsIterator.hasNext()) {
         System.out.println(" - " + utencilsIterator.next());
      }
      System.out.println();
      // Εκτύπωση συνολικού χρόνου εκτέλεσης
      System.out.println(green + "Χρόνος Εκτέλεσης : " + totalTime.get() + " λεπτά\n" + reset);
      // Ανάλυση και εκτύπωση των προτάσεων εκτέλεσης
      parseAndPrintSentences(execution);
   }

   // Αναλύει και εκτυπώνει το κείμενο της εκτέλεσης της συνταγής.
   private static void parseAndPrintSentences(String text) {
      String[] sentences = SplitLines.splitExcludingBraces(text);
      for (int i = 0; i < sentences.length; i++) {
         String sentence = sentences[i].trim();
         if (!sentence.isEmpty()) {
            System.out.println((i + 1) + ". " + sentence);
            System.out.println();
         }
      }
   }

   // Εκτυπώνει τη λίστα αγορών με τα υλικά.
   public static void printShoppingList(Iterator<Ingredient> it, int people) {
      String green = "\033[0;32m";
      String reset = "\033[0m";
      System.out.println(green + "Διάλεξες να δεις την λίστα αγορών" + reset);
      MakeCleanIngredientsList cleanIngredientsList = new MakeCleanIngredientsList();
      cleanIngredientsList.cleanList(it);
      System.out.println(green + "\nΛίστα Αγορών: \n" + reset);
      Iterator<Ingredient> cleanIt = cleanIngredientsList.getCleanIngredientIterator();
      printIngredients(cleanIt, people);
      System.out.println();
   }

   // Εκτυπώνει τη λίστα υλικών με τις αντίστοιχες ποσότητες και μονάδες μέτρησης.
   private static void printIngredients(Iterator<Ingredient> it, int people) {
      while (it.hasNext()) {
         Ingredient temp = it.next();
         if (!(temp.getAmount() == 0)) { // Έλεγχος αν η ποσότητα είναι μηδέν
            System.out.print(" - " + temp.getName() + " ");
            if (temp.getAmount() % 1 == 0) { // Έλεγχος αν η ποσότητα είναι ακέραιος αριθμός
               System.out.print((int) temp.getAmount() * people + " " + temp.getUnit());
            } else { // Διαφορετικά, εκτύπωση με 2 δεκαδικά ψηφία
               System.out.print(String.format("%.2f %s", temp.getAmount() * people, temp.getUnit()));
            }
            System.out.println();
         }
      }
   }
}