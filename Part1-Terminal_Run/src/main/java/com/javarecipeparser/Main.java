package com.javarecipeparser;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
   public static void main(String[] args) {
      String green = "\033[0;32m";
      String red = "\033[0;31m";
      String reset = "\033[0m";

      // Δημιουργία λίστας αγορών και αρχικοποίηση συνολικού χρόνου
      ShoppingList shoppingList = new ShoppingList();
      AtomicInteger totalTime = new AtomicInteger(0);

      boolean printList = false;
      int numberOfPeople = 1;
      // Έλεγχος για την επιλογή -list και την επιλογή -people
      for (int i = 0; i < args.length; i++) {
         String arg = args[i].trim();
         if (arg.equals("-list")) {
            printList = true;
            continue;
         }
         // loop για να τσεκάρει αν υπάρχει το -people και αν το ακολουθάει ένας valid
         // αριθμός
         if (arg.equalsIgnoreCase("-people")) {
            if (i + 1 < args.length) {
               try {
                  numberOfPeople = Integer.parseInt(args[i + 1].trim());
                  if (numberOfPeople <= 0) {
                     throw new NumberFormatException(red + "Number of people must be greater than zero." + reset);
                  }
                  i++;
               } catch (NumberFormatException e) {
                  throw new RuntimeException(red + "Invalid number of people after parameter -people." + reset);
               }
            } else {
               throw new RuntimeException(red + "No number provided after -people." + reset);
            }
            continue;
         }
         isValidCookFile(arg);
      }
      System.out.println(green + "Είμαι ο προσωπικός σου βοηθός μαγειρικής!" + reset);
      // Έλεγχος αν έχει δοθεί τουλάχιστον ένα αρχείο ως όρισμα
      if (args.length < 1) {
         throw new RuntimeException(
               red + "Παρακαλώ δώσε μου μια συνταγή στην μορφή αρχείου .cook file/files\n" + reset);
      }
      if (printList) {
         for (String filepath : args) {
            filepath = filepath.trim();
            // Αν βρεθεί το -list ή το -people πρέπει να παραβλειθεί
            if (filepath.equalsIgnoreCase("-list") || filepath.equalsIgnoreCase("-people")) {
               continue;
            }
            // Αν βρεθεί σκέτος αριθμός ως argument θα παραβλειθεί
            if (filepath.matches("\\d+")) {
               continue;
            }
            // Έλεγχος εγκυρότητας αρχείου .cook
            // isValidCookFile(filepath);
            File file = new File(filepath);
            // ανάλυση συνταγής
            RecipeParser parser = new RecipeParser();
            parser.parseCookFile(file, totalTime);
            // Προσθήκη υλικών στη λίστα αγορών
            Iterator<Ingredient> it = parser.getIngredientIterator();
            shoppingList.createShoppingList(it);
         }
         // Εκτύπωση της λίστας αγορών
         Iterator<Ingredient> shoppingListIterator = shoppingList.getShoppingListIngredientIterator();
         Printer.printShoppingList(shoppingListIterator, numberOfPeople);
      } else {
         // Επεξεργασία συνταγών μία προς μία
         for (String filepath : args) {
            filepath = filepath.trim();
            // Αν βρεθεί το -people πρέπει να παραβλειθεί
            if (filepath.equalsIgnoreCase("-people")) {
               continue;
            }
            // Αν βρεθεί σκέτος αριθμός ως argument θα παραβλειθεί
            if (filepath.matches("\\d+")) {
               continue;
            }
            // Έλεγχος εγκυρότητας αρχείου .cook
            // isValidCookFile(filepath);
            File file = new File(filepath);
            // Δημιουργία και ανάλυση συνταγής
            RecipeParser parser = new RecipeParser();
            parser.parseCookFile(file, totalTime);
            String execution = "";
            try {
               // Ανάγνωση περιεχομένων του αρχείου συνταγής
               execution = Files.readString(file.toPath());
            } catch (Exception e) {
               e.printStackTrace();
            }
            // Εκτύπωση της συνταγής και των λεπτομερειών
            Printer.recipePrinter(parser, execution, totalTime, numberOfPeople);
         }
      }
      System.out.println(green + "Καλή σας όρεξή!\n" + reset);
      System.out.println(green + "Είμαι εδώ για οποιεσδήποτε νέες μαγειρικές περιπέτειες!\n" + reset);
   }

   // Μέθοδος για έλεγχο εγκυρότητας αρχείου .cook
   private static void isValidCookFile(String filePath) {
      String red = "\033[0;31m";
      String reset = "\033[0m";
      try {
         Path path = Paths.get(filePath);
         // Έλεγχος αν το μονοπάτι είναι αρχείο και έχει κατάληξη .cook
         if (!(Files.isRegularFile(path) && filePath.endsWith(".cook"))) {
            System.out.println(red + "Invalid file type\\parameter:  " + filePath + reset);
            System.out
                  .println(red + "All files should end with .cook, correct parameters are: -list, -people <number>"
                        + reset);
            throw new RuntimeException();
         }
      } catch (InvalidPathException e) {
         throw new RuntimeException(red + "Invalid file path" + reset);
      }
   }
}
