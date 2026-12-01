import java.util.*;

/**
 * Collections Part 2 - TreeMap methods.
 * Run: java TreeMapMethodsDemo.java
 *
 * WHAT : A map that keeps its keys SORTED (a red-black tree, a self-balancing BST).
 * COST : get / put / remove are O(log n), slower than HashMap's O(1).
 * ORDER: natural order of the keys (Comparable), or a Comparator you pass in.
 * NULLS: NO null key (it can't be compared), null values are allowed.
 * EXTRA: navigation methods -> nearest key, ranges, first / last, descending view.
 * Real world: leaderboards, grade bands, price slabs, time-based schedules.
 */
public class TreeMapMethodsDemo {
    public static void main(String[] args) {
        // ---------- 1) Sorted by key ----------
        TreeMap<Integer, String> rollNumberVsNameMap = new TreeMap<>();
        rollNumberVsNameMap.put(30, "C");
        rollNumberVsNameMap.put(10, "A");
        rollNumberVsNameMap.put(50, "E");
        rollNumberVsNameMap.put(20, "B");
        rollNumberVsNameMap.put(40, null);       // null VALUE is fine

        System.out.println("Sorted map: " + rollNumberVsNameMap); // {10=A, 20=B, 30=C, 40=null, 50=E}

        try {
            rollNumberVsNameMap.put(null, "TEST"); // null KEY -> compareTo(null) fails
        } catch (NullPointerException e) {
            System.out.println("put(null, ..) : NullPointerException, TreeMap has no null key");
        }

        // ---------- 2) First / last ----------
        System.out.println("\nfirstKey()  : " + rollNumberVsNameMap.firstKey());
        System.out.println("lastKey()   : " + rollNumberVsNameMap.lastKey());
        System.out.println("firstEntry(): " + rollNumberVsNameMap.firstEntry());
        System.out.println("lastEntry() : " + rollNumberVsNameMap.lastEntry());

        // ---------- 3) Nearest key (for a key that is NOT in the map: 25) ----------
        System.out.println("\nfloorKey(25)   : " + rollNumberVsNameMap.floorKey(25));   // <= 25 -> 20
        System.out.println("ceilingKey(25) : " + rollNumberVsNameMap.ceilingKey(25)); // >= 25 -> 30
        System.out.println("lowerKey(20)   : " + rollNumberVsNameMap.lowerKey(20));   // <  20 -> 10
        System.out.println("higherKey(20)  : " + rollNumberVsNameMap.higherKey(20));  // >  20 -> 30
        System.out.println("lowerKey(10)   : " + rollNumberVsNameMap.lowerKey(10));   // nothing -> null

        // ---------- 4) Range views (backed by the map) ----------
        System.out.println("\nheadMap(30)       : " + rollNumberVsNameMap.headMap(30));        // keys <  30
        System.out.println("headMap(30, true) : " + rollNumberVsNameMap.headMap(30, true));  // keys <= 30
        System.out.println("tailMap(30)       : " + rollNumberVsNameMap.tailMap(30));        // keys >= 30
        System.out.println("subMap(20, 40)    : " + rollNumberVsNameMap.subMap(20, 40));     // 20 <= key < 40
        System.out.println("descendingMap()   : " + rollNumberVsNameMap.descendingMap());

        // ---------- 5) Remove from the ends ----------
        System.out.println("\npollFirstEntry(): " + rollNumberVsNameMap.pollFirstEntry());
        System.out.println("pollLastEntry() : " + rollNumberVsNameMap.pollLastEntry());
        System.out.println("After polls     : " + rollNumberVsNameMap);

        // ---------- 6) Custom order with a Comparator ----------
        Map<String, Integer> leaderboard = new TreeMap<>(Comparator.reverseOrder());
        leaderboard.put("Rahul", 82);
        leaderboard.put("Ankit", 91);
        leaderboard.put("Zoya", 77);
        System.out.println("\nNames Z -> A: " + leaderboard);

        // Case-insensitive keys: "apple" and "APPLE" are the SAME key
        Map<String, Integer> stock = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        stock.put("apple", 10);
        stock.put("APPLE", 25);                  // replaces the value, comparator says equal
        System.out.println("Case-insensitive: " + stock); // {apple=25}

        // ---------- 7) Real use: marks -> grade with floorEntry ----------
        TreeMap<Integer, String> gradeBands = new TreeMap<>();
        gradeBands.put(0, "F");
        gradeBands.put(40, "D");
        gradeBands.put(60, "C");
        gradeBands.put(75, "B");
        gradeBands.put(90, "A");

        for (int marks : new int[] {35, 60, 74, 98}) {
            // floorEntry = the biggest band start that is <= marks. No if-else ladder needed.
            System.out.println("marks " + marks + " -> grade " + gradeBands.floorEntry(marks).getValue());
        }
    }
}

/*
Interview points
 - HashMap vs LinkedHashMap vs TreeMap:
     order      : none        | insertion / access | sorted by key
     speed      : O(1)        | O(1)               | O(log n)
     null key   : one         | one                | not allowed
 - TreeMap uses compareTo()/compare(), NOT equals()/hashCode(), to decide if two keys are the same
   (see the case-insensitive example). Keep the comparator consistent with equals.
 - Keys must be Comparable or you must pass a Comparator, otherwise put() throws ClassCastException.
 - headMap / tailMap / subMap are VIEWS: changes to them change the original map.
 - TreeMap implements NavigableMap (and SortedMap); TreeSet is built on top of TreeMap.
*/
