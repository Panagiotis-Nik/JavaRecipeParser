package com.javarecipeparser;

import java.util.ArrayList;
import java.util.Iterator;

public class MakeCleanIngredientsList implements MakeCleanList<Ingredient> {
   private ArrayList<Ingredient> cleanIngredientsList = new ArrayList<>();

   // Μέθοδος για την επιστροφή iterator της καθαρισμένης λίστας υλικών
   public Iterator<Ingredient> getCleanIngredientIterator() {
      return cleanIngredientsList.iterator();
   }

   // Δημιουργία νέας καθαρισμένης λίστας υλικών
   public MakeCleanIngredientsList() {
      this.cleanIngredientsList = new ArrayList<>();
   }

   // Υλοποίηση της μεθόδου για καθαρισμό της λίστας υλικών
   @Override
   public void cleanList(Iterator<Ingredient> it) {
      ArrayList<Ingredient> tempList = new ArrayList<>();
      it.forEachRemaining(tempList::add); // Μεταφορά των υλικών σε προσωρινή λίστα

      // Επανάληψη για κάθε υλικό στην προσωρινή λίστα
      for (int i = 0; i < tempList.size(); i++) {
         Ingredient ingredient = convertToCommonUnit(tempList.get(i)); // Μετατροπή μονάδων
         String unit = ingredient.getUnit();
         String name = ingredient.getName().toLowerCase();
         // Μείωση ονόματος κατά δύο γράμματα για να προστίθενται και α υλικά που είναι
         // σε πληθυντικό π.χ αυγό/αυγά, μπανάνα/μπανάνες
         String reducedName = name.substring(0, name.length() - 2);
         double amount = ingredient.getAmount();
         boolean exists = false;
         // Έλεγχος για παρόμοια υλικά στην προσωρινή λίστα
         for (int j = i + 1; j < tempList.size(); j++) {
            Ingredient tempIngredient = convertToCommonUnit(tempList.get(j));
            String tempUnit = tempIngredient.getUnit();
            String check = tempIngredient.getName().toLowerCase();
            String reducedCheck = check.substring(0, check.length() - 2);
            // Αν το όνομα και η μονάδα μέτρησης είναι ίδια προστίθενται τα ποσά των
            // προϊόντων.
            if (reducedName.equals(reducedCheck) && unit.equals(tempUnit)) {
               amount += tempIngredient.getAmount(); // Προσθήκη ποσότητας
            }
         }
         // Έλεγχος αν το υλικό υπάρχει ήδη στην καθαρισμένη λίστα
         for (int k = 0; k < cleanIngredientsList.size(); k++) {
            String tempName = cleanIngredientsList.get(k).getName();
            String measure = cleanIngredientsList.get(k).getUnit();
            tempName = tempName.substring(0, tempName.length() - 2);
            if (tempName.equals(reducedName) && measure.equals(unit)) {
               exists = true;
               break;
            }
         }
         // Προσθήκη του υλικού στην καθαρισμένη λίστα αν δεν υπάρχει ήδη
         if (!exists) {
            cleanIngredientsList.add(new Ingredient(name, ingredient.getUnit(), Math.floor(amount * 100) / 100.0));
         }
      }
   }

   // Μέθοδος για μετατροπή των υλικών σε κοινές μονάδες μέτρησης
   public Ingredient convertToCommonUnit(Ingredient ingredient) {
      String unit = ingredient.getUnit();
      double quantity = ingredient.getAmount();
      double commonAmount;
      String commonUnit = ingredient.getUnit();

      // Μετατροπή των μονάδων μέτρησης
      switch (unit) {
         case "κούπα":
         case "κούπες":
         case "φλιτζάνι":
         case "φλιτζάνια":
         case "cup":
         case "cups":
            commonAmount = quantity * 16; // Μετατροπή σε κουταλιές της σούπας (tbsp)
            commonUnit = "tbsp";
            break;
         case "κσ":
         case "κ.σ.":
         case "κουταλιά της σούπας":
         case "tablespoon":
         case "tbsp":
            commonAmount = quantity;
            commonUnit = "tbsp";
            break;
         case "κγ":
         case "κ.γ.":
         case "κουταλιά του γλυκού":
         case "teaspoon":
         case "tsp":
            commonAmount = quantity / 3.0; // Μετατροπή σε κουταλιές της σούπας
            commonUnit = "tbsp";
            break;
         case "kg":
         case "κιλό":
         case "κιλά":
            commonAmount = quantity * 1000; // Μετατροπή σε γραμμάρια
            commonUnit = "gr";
            break;
         case "gr":
         case "γραμμάρια":
         case "γραμ":
         case "πρέζα":
         case "πρέζες":
            commonAmount = quantity;
            commonUnit = "gr";
            break;
         case "L":
         case "λίτρα":
         case "λίτρο":
            commonAmount = quantity * 1000; // Μετατροπή σε ml
            commonUnit = "ml";
            break;
         case "ml":
            commonAmount = quantity;
            break;
         default:
            commonAmount = quantity;
      }
      return new Ingredient(ingredient.getName(), commonUnit, commonAmount);
   }
}
