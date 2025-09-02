
package com.example.obd2;

import java.util.ArrayList;
import java.util.List;

public class PidDecoder {

    public static int[] extractPublic(String raw) {
        // Extract hex bytes from OBD reply like: "41 0C 1A F8 >"
        String cleaned = raw.replaceAll("[^0-9A-Fa-f]", " ").trim();
        String[] parts = cleaned.split("\\s+");
        List<Integer> vals = new ArrayList<>();
        for (String p : parts) {
            if (p.length() == 0) continue;
            try {
                vals.add(Integer.parseInt(p, 16));
            } catch (Exception ignored) {}
        }
        int[] arr = new int[vals.size()];
        for (int i = 0; i < vals.size(); i++) arr[i] = vals.get(i);
        return arr;
    }

    public static Integer parseRPM(String raw) {
        int[] b = extractBytes(raw);
        // Expect 41 0C A B
        for (int i = 0; i + 3 < b.length; i++) {
            if (b[i] == 0x41 && b[i+1] == 0x0C) {
                int A = b[i+2], B = b[i+3];
                return ((A * 256) + B) / 4;
            }
        }
        return null;
    }

    public static Integer parseSpeed(String raw) {
        int[] b = extractBytes(raw);
        for (int i = 0; i + 2 < b.length; i++) {
            if (b[i] == 0x41 && b[i+1] == 0x0D) {
                return b[i+2];
            }
        }
        return null;
    }

    public static Integer parseTemp(String raw) {
        int[] b = extractBytes(raw);
        for (int i = 0; i + 2 < b.length; i++) {
            if (b[i] == 0x41 && b[i+1] == 0x05) {
                return b[i+2] - 40;
            }
        }
        return null;
    }

    public static Integer parsePercent(String raw) {
        int[] b = extractBytes(raw);
        for (int i = 0; i + 2 < b.length; i++) {
            if (b[i] == 0x41 && b[i+1] == 0x11) {
                return Math.round((b[i+2] * 100f) / 255f);
            }
        }
        return null;
    }

    public static Integer parseMAP(String raw) {
        int[] b = extractBytes(raw);
        for (int i = 0; i + 2 < b.length; i++) {
            if (b[i] == 0x41 && b[i+1] == 0x0B) {
                return b[i+2];
            }
        }
        return null;
    }

    public static Float parseMAF(String raw) {
        int[] b = extractBytes(raw);
        for (int i = 0; i + 3 < b.length; i++) {
            if (b[i] == 0x41 && b[i+1] == 0x10) {
                int A = b[i+2], B = b[i+3];
                return ((A * 256) + B) / 100.0f;
            }
        }
        return null;
    }

    public static java.util.List<String> parseDTCs(String raw) {
        int[] b = extractBytes(raw);
        List<String> out = new ArrayList<>();
        // Mode 03 response begins with 43, then pairs of bytes per DTC
        int start = -1;
        for (int i = 0; i < b.length; i++) {
            if (b[i] == 0x43) { start = i + 1; break; }
        }
        if (start == -1) return out;
        for (int i = start; i + 1 < b.length; i += 2) {
            int A = b[i], B = b[i+1];
            if (A == 0 && B == 0) break;
            out.add(formatDtc(A, B));
        }
        return out;
    }

    private static String formatDtc(int A, int B) {
        char[] first = {'P','C','B','U'};
        int type = (A & 0xC0) >> 6;
        int d1 = (A & 0x30) >> 4;
        int d2 = (A & 0x0F);
        int d3 = (B & 0xF0) >> 4;
        int d4 = (B & 0x0F);
        return "" + first[type] + d1 + d2 + d3 + d4;
    }
}
