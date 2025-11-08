package com.javarecipeparser;

import java.util.Iterator;

// interface για τις δυο classes makeCleanInredientList/makeCleanUtencilsList
public interface MakeCleanList<E> {
   void cleanList(Iterator<E> it);
}
