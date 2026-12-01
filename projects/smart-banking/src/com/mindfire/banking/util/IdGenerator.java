package com.mindfire.banking.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Creates ids with a prefix and a running number: CUS-1, CUS-2, CUS-3 and so on.
 * Each kind of entity gets its own generator, created in Main.
 */
public class IdGenerator {

    private final String prefix;
    private final AtomicLong counter = new AtomicLong();

    /**
     * @param prefix text before the number, for example "CUS"
     */
    public IdGenerator(String prefix) {
        this.prefix = prefix;
    }

    /**
     * Returns the next id. AtomicLong makes this safe even if two threads ask at the same time.
     *
     * @return a new id, for example "CUS-1"
     */
    public String nextId() {
        return prefix + "-" + counter.incrementAndGet();
    }
}
