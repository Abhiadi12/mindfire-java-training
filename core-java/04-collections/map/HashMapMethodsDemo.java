import java.util.*;

/**
 * Collections Part 2 - HashMap methods (same example as the PDF).
 * Run: java HashMapMethodsDemo.java
 */
public class HashMapMethodsDemo {
    public static void main(String[] args) {
        Map<Integer, String> rollNumberVsNameMap = new HashMap<>();
        rollNumberVsNameMap.put(null, "TEST"); // HashMap allows ONE null key
        rollNumberVsNameMap.put(0, null); // and any number of null values
        rollNumberVsNameMap.put(1, "A");
        rollNumberVsNameMap.put(2, "B");

        // putIfAbsent: writes only if key is missing OR its current value is null
        rollNumberVsNameMap.putIfAbsent(null, "test"); // ignored, null -> "TEST" already
        rollNumberVsNameMap.putIfAbsent(0, "ZERO"); // written, old value was null
        rollNumberVsNameMap.putIfAbsent(3, "C"); // written, key was missing

        for (Map.Entry<Integer, String> entryMap : rollNumberVsNameMap.entrySet()) {
            System.out.println("Key: " + entryMap.getKey() + " value: " + entryMap.getValue());
        }

        System.out.println("isEmpty(): " + rollNumberVsNameMap.isEmpty());
        System.out.println("size: " + rollNumberVsNameMap.size());
        System.out.println("containsKey(3): " + rollNumberVsNameMap.containsKey(3));
        System.out.println("containsValue(\"A\"): " + rollNumberVsNameMap.containsValue("A"));
        System.out.println("get(1): " + rollNumberVsNameMap.get(1));
        System.out.println("get(9): " + rollNumberVsNameMap.getOrDefault(9, "default value"));
        System.out.println("remove(null): " + rollNumberVsNameMap.remove(null));

        for (Map.Entry<Integer, String> entryMap : rollNumberVsNameMap.entrySet()) {
            System.out.println("Key: " + entryMap.getKey() + " value: " + entryMap.getValue());
        }

        // keySet() - a VIEW backed by the map
        for (Integer key : rollNumberVsNameMap.keySet()) {
            System.out.println("Key: " + key);
        }

        // values()
        Collection<String> values = rollNumberVsNameMap.values();
        for (String value : values) {
            System.out.println("value: " + value);
        }

        // delete the key
        rollNumberVsNameMap.remove(2);
        System.out.println("After removing key 2, size: " + rollNumberVsNameMap.size());
    }
}