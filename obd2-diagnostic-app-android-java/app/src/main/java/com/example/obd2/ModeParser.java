
package com.example.obd2;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Generic parser for Mode 05/06 as per SAE J1979 common formats.
 * This is a best-effort parser; actual encodings vary by ECU.
 */
public class ModeParser {

    private static final Pattern HEX = Pattern.compile("([0-9A-Fa-f]{2})");

    private static List<Integer> bytesFromRaw(String raw) {
        Matcher m = HEX.matcher(raw.replace("\r"," ").replace("\n"," "));
        List<Integer> out = new ArrayList<>();
        while (m.find()) out.add(Integer.parseInt(m.group(1), 16));
        return out;
    }

    public static class TestResult {
        public String id;     // TID/MID like "06-01" or "05-21"
        public String label;  // simple label
        public Double value;  // measured value
        public Double min;
        public Double max;
        public Boolean pass;  // null if unknown
        public String raw;
    }

    /** Mode 06 generic: 46 <TID> <A> <B> <C> <D> ... pairs per record (value=A*256+B, min=C*256+D) */
    public static List<TestResult> parseMode06(String raw) {
        List<Integer> b = bytesFromRaw(raw);
        List<TestResult> out = new ArrayList<>();
        for (int i = 0; i+5 < b.size(); i++) {
            if (b.get(i) == 0x46) { // 0x46 => response to 0x06
                try {
                    int tid = b.get(i+1);
                    int A = b.get(i+2), Bv = b.get(i+3), C = b.get(i+4), D = b.get(i+5);
                    double val = (A*256.0 + Bv);
                    double min = (C*256.0 + D);
                    // Try to read optional max if present
                    Double max = null;
                    if (i+7 < b.size()) {
                        int E = b.get(i+6), F = b.get(i+7);
                        // Heuristic: if looks like max > 0 and E/F are not '>' or ELM artefacts
                        if (E != 0x3E && F != 0x3E) {
                            max = (E*256.0 + F);
                        }
                    }
                    TestResult tr = new TestResult();
                    tr.id = String.format("TID %02X", tid);
                    tr.label = "On-board monitor test";
                    tr.value = val;
                    tr.min = min;
                    tr.max = max;
                    if (max != null) tr.pass = (val >= min && val <= max);
                    else tr.pass = (val >= min);
                    tr.raw = raw.trim();
                    out.add(tr);
                    i += 5;
                } catch (Exception ignored) {}
            }
        }
        return out;
    }

    /** Mode 05: 45 <TID> <A> <B> <C> <D>... similar to Mode 06 for some ECUs */
    public static List<TestResult> parseMode05(String raw) {
        List<Integer> b = bytesFromRaw(raw);
        List<TestResult> out = new ArrayList<>();
        for (int i = 0; i+5 < b.size(); i++) {
            if (b.get(i) == 0x45) {
                try {
                    int tid = b.get(i+1);
                    int A = b.get(i+2), Bv = b.get(i+3), C = b.get(i+4), D = b.get(i+5);
                    double val = (A*256.0 + Bv);
                    double min = (C*256.0 + D);
                    Double max = null;
                    if (i+7 < b.size()) {
                        int E = b.get(i+6), F = b.get(i+7);
                        if (E != 0x3E && F != 0x3E) max = (E*256.0 + F);
                    }
                    TestResult tr = new TestResult();
                    tr.id = String.format("O2 TID %02X", tid);
                    tr.label = "O2 sensor/varmer test";
                    tr.value = val;
                    tr.min = min;
                    tr.max = max;
                    if (max != null) tr.pass = (val >= min && val <= max);
                    else tr.pass = (val >= min);
                    tr.raw = raw.trim();
                    out.add(tr);
                    i += 5;
                } catch (Exception ignored) {}
            }
        }
        return out;
    }

    public static String formatResults(List<TestResult> list) {
        if (list == null || list.isEmpty()) return "(ingen resultater)";
        StringBuilder sb = new StringBuilder();
        for (TestResult t : list) {
            sb.append(t.id).append(" – ").append(t.label).append("\n");
            sb.append("  Værdi: ").append(fmt(t.value));
            if (t.min != null) sb.append(" | Min: ").append(fmt(t.min));
            if (t.max != null) sb.append(" | Max: ").append(fmt(t.max));
            if (t.pass != null) sb.append(" | ").append(t.pass ? "PASS" : "FAIL");
            sb.append("\n");
        }
        return sb.toString();
    }

    private static String fmt(Double d) { return d == null ? "-" : String.format(java.util.Locale.US, "%.0f", d); }
}
