
package com.example.obd2;

import java.util.*;

public class ObdExtras {

    // VAG-aware helpers below

    public static Map<String,String> parseReadiness(String raw) {
        // PID 01: MIL + monitors. Here we just return raw bytes for brevity.
        Map<String,String> m = new LinkedHashMap<>();
        int[] b = PidDecoder.extractPublic(raw);
        if (b.length >= 6 && b[0] == 0x41 && b[1] == 0x01) {
            int A = b[2];
            m.put("MIL", ((A & 0x80) != 0) ? "ON" : "OFF");
            m.put("DTC_count", String.valueOf(A & 0x7F));
            m.put("MonitorsByteB", String.valueOf(b[3]));
            m.put("MonitorsByteC", String.valueOf(b[4]));
            m.put("MonitorsByteD", String.valueOf(b[5]));
        } else {
            m.put("raw", raw);
        }
        return m;
    }

    public static Map<String,String> parseVIN(String raw) {
        Map<String,String> m = new LinkedHashMap<>();
        // Mode 09 PID 02 VIN parsing varies; simplest is to extract ASCII
        String ascii = raw.replaceAll("[^0-9A-Fa-f]", "");
        // Fallback: just return raw
        m.put("raw", raw);
        return m;
    }

    public static List<String> parseFreezeFrame(String raw) {
        List<String> out = new ArrayList<>();
        out.add(raw.trim());
        return out;
    }

    public static List<String> parseMode05(String raw) {
        List<String> out = new ArrayList<>();
        out.add("Mode 05 (O2 tests) råt svar:");
        out.add(raw.trim());
        return out;
    }

    public static List<String> parseMode06(String raw) {
        List<String> out = new ArrayList<>();
        out.add("Mode 06 (On‑board monitorer) råt svar:");
        out.add(raw.trim());
        return out;
    }
}
