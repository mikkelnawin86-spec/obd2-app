
package com.example.obd2;
import java.util.*;

public class Labeler {
    private static final Map<String,String> PID = new HashMap<>();
    private static final Map<String,String> M09 = new HashMap<>();
    static {
        PID.put("010C", "RPM");
        PID.put("010D", "Hastighed (km/t)");
        PID.put("0105", "Kølevæske (°C)");
        PID.put("0111", "Throttle (%)");
        PID.put("010B", "MAP (kPa)");
        PID.put("0110", "MAF (g/s)");
        PID.put("0101", "I/M Readiness");
        PID.put("03",   "Fejlkoder (DTC)");
        PID.put("04",   "Slet fejlkoder (DTC)");
        PID.put("0200", "Freeze Frame – supported");
        PID.put("0201", "Freeze Frame – Frame 1");
        PID.put("0500", "Mode 05 – O2 tests (supported)");
        PID.put("0600", "Mode 06 – On-board monitorer");
        M09.put("0902", "VIN");
        M09.put("0904", "CALID (kalibrering ID)");
        M09.put("0906", "CVN (kalibrerings-verifikationsnummer)");
    }
    public static String ofPid(String cmd) { return PID.getOrDefault(cmd, cmd); }
    public static String ofM09(String cmd) { return M09.getOrDefault(cmd, cmd); }
}
