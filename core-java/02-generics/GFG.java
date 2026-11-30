import java.util.*;

class GFG {
    public static void main(String[] args) {

        // Declaring the ArrayList
        Collection<String> gfg = new ArrayList<>();

        // Adding elements
        gfg.add("Abhishek Rout");
        gfg.add("Vaibhav Kamble");
        gfg.add("Anupam Kumar");

        // Iterating using enhanced for loop
        for (String name : gfg) {
            System.out.println("Name : " + name);
        }
    }
}

// using iterator()
class GFG2 {
    public static void main(String[] args) {

        // Declaring the ArrayList
        List<String> gfg = new ArrayList<>();
        // Adding elements
        gfg.add("Abhishek Rout");
        gfg.add("Vaibhav Kamble");
        gfg.add("Anupam Kumar");

        Iterator<String> it = gfg.iterator();
        while (it.hasNext()) {
            System.out.println("Name : " + it.next());
        }
    }
}

// using normal for loop
class GFG3 {
    public static void main(String[] args) {
        // Declaring the ArrayList
        List<String> gfg = new ArrayList<>();
        // Adding elements
        gfg.add("Abhishek Rout");
        gfg.add("Vaibhav Kamble");
        gfg.add("Anupam Kumar");

        for (int i = 0; i < gfg.size(); i++) {
            System.out.println("Name : " + gfg.get(i));
        }
    }
}

// using forEach() method
class GFG4 {
    public static void main(String[] args) {
        Set<String> gfg = new HashSet<>();
        gfg.add("Abhishek Rout");
        gfg.add("Vaibhav Kamble");
        gfg.add("Anupam Kumar");

        // HashSet has no order: names may print in a different order than added
        gfg.forEach((item) -> {
            System.out.println("Name : " + item);
        });
    }
}
