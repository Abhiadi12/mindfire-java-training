import java.util.*;

// Generic class
class Pair<T, S> {
    T x;
    S y;
}

class Program2 {
    public static void main(String[] args) {
        // Creating object of generic class
        Pair<Integer, String> p = new Pair<Integer, String>();

        // Compiles fine
        p.x = 12;

        // Compiles fine
        p.y = "GfG";

        // Shows compile-time error
        // FIX: commented out so the folder compiles. Uncomment one line to see javac's error:
        //   error: incompatible types: String cannot be converted to Integer
        // Integer i = (Integer) p.y;
        // String str = (String) p.x;

        // No cast needed: the compiler already knows the types
        Integer i = p.x;
        String str = p.y;
        System.out.println(i + " " + str);
    }
}

// another reason for generics is to write more reusable code
