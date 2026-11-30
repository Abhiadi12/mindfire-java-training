import java.util.*;

public class Program5 {
    public static <T> void printCollection(Collection<T> c) {
        for (T e : c) {
            System.out.print(e + " ");
        }
        System.out.println();
    }

    public static void removeEvenNumber(Collection<Integer> c) {
        Iterator<Integer> it = c.iterator();
        while (it.hasNext()) {
            Integer i = it.next();
            if (i % 2 == 0) {
                it.remove();
            }
        }
    }

    public static void main(String[] args) {
        Collection<Integer> c1 = new ArrayList<>();
        c1.add(1);
        c1.add(2);
        c1.add(3);
        c1.add(4);

        removeEvenNumber(c1);
        printCollection(c1);
    }
}
