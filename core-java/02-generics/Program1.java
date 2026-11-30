// this can cause run time exceptions
// Object class
// FIX: renamed Pair -> ObjectPair, because Program2 also declares a class named Pair
//      and every class in this folder shares one (default) package.
class ObjectPair {
    Object x;
    Object y;
}

class Program1 {
    public static void main(String[] args) {
        ObjectPair p = new ObjectPair();

        // Compiles fine
        p.x = 12;

        // Compiles fine
        p.y = "GfG";

        // Throws a ClassCastException
        // (java.lang.Integer cannot be cast to java.lang.String)
        String str = (String) p.x;
    }
}

// Runtime error
// So generics design
