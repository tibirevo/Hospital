package org.example.hospital.service;

import java.math.BigInteger;
import java.util.Comparator;

public final class NormalOrderComparator {

    public static final Comparator<String> INSTANCE = (s1, s2) -> {
        if (s1 == null && s2 == null) return 0;
        if (s1 == null) return 1;
        if (s2 == null) return -1;

        String[] parts1 = s1.split("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)");
        String[] parts2 = s2.split("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)");

        int minLength = Math.min(parts1.length, parts2.length);
        for (int i = 0; i < minLength; i++) {
            String p1 = parts1[i];
            String p2 = parts2[i];

            int cmp;
            if (p1.matches("\\d+") && p2.matches("\\d+")) {
                cmp = new BigInteger(p1).compareTo(new BigInteger(p2));
            } else {
                cmp = p1.compareToIgnoreCase(p2);
            }
            if (cmp != 0) {
                return cmp;
            }
        }
        return Integer.compare(parts1.length, parts2.length);
    };

    private NormalOrderComparator() {}
}