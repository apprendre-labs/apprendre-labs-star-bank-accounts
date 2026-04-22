package com.starbank.accounts.utils;

import java.util.concurrent.atomic.AtomicLong;

public class CustomerIdGenerator {

    private static final String PREFIX = "C";
    private static final int TOTAL_LENGTH = 10; // C + 9 digits


    /**
     * Generates a customer ID with a specific sequence number
     * @param sequenceNumber The sequence number to use
     * @return Generated customer ID
     */
    public static String generateCustomerId(long sequenceNumber) {
        return String.format("%s%0" + (TOTAL_LENGTH - 1) + "d", PREFIX, sequenceNumber);
    }


}

