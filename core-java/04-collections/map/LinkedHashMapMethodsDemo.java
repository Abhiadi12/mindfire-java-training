import java.util.*;

/**
 * Collections Part 2 - LinkedHashMap methods.
 * Run: java LinkedHashMapMethodsDemo.java
 *
 * WHAT : A HashMap + a doubly linked list running through all entries.
 *        Same O(1) get/put as HashMap, but iteration order is PREDICTABLE.
 * ORDER: 1) insertion order (default)  -> order in which keys were first put
 *        2) access order (opt-in)      -> least recently used first, most recently used last
 * NULLS: same as HashMap -> one null key, any number of null values.
 * Real world: LRU caches, keeping JSON fields / form fields in the order they arrived.
 */
public class LinkedHashMapMethodsDemo {
    public static void main(String[] args) {
        // ---------- 1) Insertion order ----------
        Map<Integer, String> rollNumberVsNameMap = new LinkedHashMap<>();
        rollNumberVsNameMap.put(3, "C");
        rollNumberVsNameMap.put(1, "A");
        rollNumberVsNameMap.put(2, "B");
        rollNumberVsNameMap.put(null, "TEST"); // one null key allowed, like HashMap

        System.out.println("Insertion order : " + rollNumberVsNameMap); // {3=C, 1=A, 2=B, null=TEST}

        // Re-putting an existing key updates the value but does NOT move it
        rollNumberVsNameMap.put(3, "C-updated");
        System.out.println("After put(3, ..) : " + rollNumberVsNameMap); // 3 is still first

        // Remove and put again -> now it goes to the end
        rollNumberVsNameMap.remove(3);
        rollNumberVsNameMap.put(3, "C");
        System.out.println("Remove + put(3)  : " + rollNumberVsNameMap); // 3 is now last

        // All HashMap methods work the same way
        System.out.println("get(1): " + rollNumberVsNameMap.get(1));
        System.out.println("containsKey(null): " + rollNumberVsNameMap.containsKey(null));

        // ---------- 2) Java 21 SequencedMap methods ----------
        LinkedHashMap<Integer, String> seq = new LinkedHashMap<>(rollNumberVsNameMap);
        System.out.println("\nfirstEntry(): " + seq.firstEntry());
        System.out.println("lastEntry() : " + seq.lastEntry());
        seq.putFirst(0, "ZERO");                 // insert at the front
        seq.putLast(9, "NINE");                  // insert at the end
        System.out.println("putFirst/putLast : " + seq);
        System.out.println("reversed()       : " + seq.reversed());
        System.out.println("pollFirstEntry() : " + seq.pollFirstEntry() + " -> " + seq);

        // ---------- 3) Access order ----------
        // constructor(initialCapacity, loadFactor, accessOrder = true)
        Map<String, Integer> recentlyViewed = new LinkedHashMap<>(16, 0.75f, true);
        recentlyViewed.put("iphone", 1);
        recentlyViewed.put("laptop", 2);
        recentlyViewed.put("shoes", 3);
        recentlyViewed.get("iphone");            // touching a key moves it to the END
        System.out.println("\nAccess order after get(iphone): " + recentlyViewed); // {laptop, shoes, iphone}

        // ---------- 4) LRU cache in a few lines ----------
        LruCache<Integer, String> cache = new LruCache<>(3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        cache.get(1);                            // 1 is now most recently used
        cache.put(4, "D");                       // over capacity -> evicts eldest = 2
        System.out.println("LRU cache (capacity 3): " + cache); // {3=C, 1=A, 4=D}
    }

    // removeEldestEntry() is called after every put; returning true removes the eldest entry.
    // With accessOrder = true, the eldest entry is the LEAST RECENTLY USED one.
    static class LruCache<K, V> extends LinkedHashMap<K, V> {
        private static final long serialVersionUID = 1L; // LinkedHashMap is Serializable (more on Serialization day)
        private final int capacity;

        LruCache(int capacity) {
            super(16, 0.75f, true);
            this.capacity = capacity;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > capacity;
        }
    }
}

/*
Interview points
 - HashMap vs LinkedHashMap: same O(1) operations; LinkedHashMap keeps order at the cost of
   extra memory (before/after pointers in every entry).
 - Re-inserting an existing key does NOT change insertion order.
 - accessOrder = true + removeEldestEntry() = the classic LRU cache question.
 - In access-order mode even get() changes the structure, so iterating while calling get()
   throws ConcurrentModificationException.
 - Not thread-safe: wrap with Collections.synchronizedMap(...) if shared between threads.
*/
