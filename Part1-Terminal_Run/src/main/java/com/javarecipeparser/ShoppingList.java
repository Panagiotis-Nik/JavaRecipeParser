package com.javarecipeparser;

import java.util.ArrayList;
import java.util.Iterator;

public class ShoppingList {
    private ArrayList<Ingredient> shoppingList = new ArrayList<>(); // Λίστα για τα υλικά που πρέπει να αγοραστούν
    // Κατασκευαστής που αρχικοποιεί τη λίστα αγορών.

    public ShoppingList() {
        this.shoppingList = new ArrayList<>();
    }

    public void createShoppingList(Iterator<Ingredient> it) {
        // Μέθοδος που βάζει όλα τα υλικά μέσα στη λίστα αγορών
        while (it.hasNext()) {
            shoppingList.add(it.next());
        }
    }

    // Επιστρέφει έναν iterator για τη λίστα των υλικών που περιέχονται στη λίστα
    // αγορών.
    public Iterator<Ingredient> getShoppingListIngredientIterator() {
        return shoppingList.iterator();
    }
}
