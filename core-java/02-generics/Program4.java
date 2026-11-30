import java.util.ArrayList;
import java.util.List;

/*
 *  // Bulk Operations
    boolean containsAll(Collection<?> c)
    boolean addAll(Collection<? extends E> c)
    boolean removeAll(Collection<?> c)
    boolean removeIf(Predicate<? super E> filter)
 */
// FIX: List.of(...) returns an IMMUTABLE list. containsAll only reads, so it works,
//      but addAll / removeAll / removeIf throw UnsupportedOperationException on it.
//      Lists we modify are now copied into a mutable ArrayList first.
public class Program4 {

  public static void main(String[] args) {
   // write example for containsAll
    List<String> list = List.of("apple", "banana", "cherry");
    List<String> list2 = List.of("apple", "banana");
    System.out.println(list.containsAll(list2)); // true
    // write example for addAll
    List<String> list3 = new ArrayList<>(List.of("apple", "banana", "cherry"));
    List<String> list4 = List.of("apple", "banana");
    System.out.println(list3.addAll(list4)); // true
    System.out.println(list3); // [apple, banana, cherry, apple, banana]
    // write example for removeAll
    List<String> list5 = new ArrayList<>(List.of("apple", "banana", "cherry"));
    List<String> list6 = List.of("apple", "banana");
    System.out.println(list5.removeAll(list6)); // true
    System.out.println(list5); // [cherry]
    // write example for removeIf
    List<String> list7 = new ArrayList<>(List.of("apple", "banana", "cherry"));
    System.out.println(list7.removeIf(s -> s.equals("cherry"))); // true (something was removed)
    System.out.println(list7); // [apple, banana]
  }
}
