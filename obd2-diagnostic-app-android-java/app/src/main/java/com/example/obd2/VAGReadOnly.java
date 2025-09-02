
package com.example.obd2;

import java.util.*;

public class VAGReadOnly {

    private static final Map<String,String> DTC_MAP = new HashMap<>();
    static {
        // Small illustrative subset (generic + common VAG manufacturer-specific interpretations)
        DTC_MAP.put("P0171", "System too lean (Bank 1) – på VAG: falsk luft, MAF, brændstoftryk");
        DTC_MAP.put("P0300", "Random/Multiple Cylinder Misfire Detected");
        DTC_MAP.put("P0301", "Cylinder 1 Misfire Detected");
        DTC_MAP.put("P0302", "Cylinder 2 Misfire Detected");
        DTC_MAP.put("P0303", "Cylinder 3 Misfire Detected");
        DTC_MAP.put("P0304", "Cylinder 4 Misfire Detected");
        DTC_MAP.put("P0420", "Catalyst System Efficiency Below Threshold (Bank 1)");
        DTC_MAP.put("P0101", "MAF Circuit Range/Performance – på VAG ofte MAF/indsugningslæk");
        DTC_MAP.put("P1128", "Long Term Fuel Trim, Add.Fuel (Bank1) System too Lean (VAG-specifik)");
        DTC_MAP.put("P1297", "Pressure Drop Between Turbo and Throttle Valve (check DV/N75/vakuum) (VAG)");
    
        DTC_MAP.put("P0170", "Fuel Trim Bank 1 (malfunction) – ofte MAF/indsugning på VAG");
        DTC_MAP.put("P0172", "System too rich (Bank 1)");
        DTC_MAP.put("P0305", "Cylinder 5 Misfire Detected");
        DTC_MAP.put("P0306", "Cylinder 6 Misfire Detected");
        DTC_MAP.put("P0307", "Cylinder 7 Misfire Detected");
        DTC_MAP.put("P0308", "Cylinder 8 Misfire Detected");
        DTC_MAP.put("P0322", "Ignition/Distributor Engine Speed Input Circuit No Signal (VAG klassiker)");
        DTC_MAP.put("P0335", "Crankshaft Position Sensor A Circuit");
        DTC_MAP.put("P0340", "Camshaft Position Sensor Circuit");
        DTC_MAP.put("P0401", "EGR Flow Insufficient");
        DTC_MAP.put("P0411", "Secondary Air Injection Incorrect Flow");
        DTC_MAP.put("P0440", "EVAP System Malfunction");
        DTC_MAP.put("P0441", "EVAP Incorrect Purge Flow (VAG: N80/utæthed)");
        DTC_MAP.put("P0442", "EVAP Small Leak Detected");
        DTC_MAP.put("P0455", "EVAP Gross Leak Detected");
        DTC_MAP.put("P0507", "Idle Control System RPM Higher Than Expected");
        DTC_MAP.put("P1127", "Long Term Fuel Trim, System too Rich (Bank1) (VAG)");
        DTC_MAP.put("P1296", "Cooling System Malfunction (VAG: G62 termostat/temperatursensor)");
        DTC_MAP.put("P1556", "Charge Pressure Control: Negative Deviation (VAG: underboost)");
        DTC_MAP.put("P1557", "Charge Pressure Control: Positive Deviation (VAG: overboost)");
        DTC_MAP.put("P0102", "MAF Circuit Low Input");
        DTC_MAP.put("P0103", "MAF Circuit High Input");
        DTC_MAP.put("P0112", "IAT Sensor Low Input");
        DTC_MAP.put("P0113", "IAT Sensor High Input");
        DTC_MAP.put("P0130", "O2 Sensor Circuit (Bank1-Sensor1)");
        DTC_MAP.put("P0134", "O2 Sensor No Activity Detected (B1S1)");
        DTC_MAP.put("P0140", "O2 Sensor No Activity Detected (B1S2)");
        DTC_MAP.put("P0141", "O2 Heater Circuit Malfunction (B1S2)");
        DTC_MAP.put("P0150", "O2 Sensor Circuit (Bank2-Sensor1)");
        DTC_MAP.put("P0309", "Cylinder 9 Misfire Detected");
        DTC_MAP.put("P0310", "Cylinder 10 Misfire Detected");
        DTC_MAP.put("P1136", "Long Term Fuel Trim; Bank 1; System too Lean (VAG)");
        DTC_MAP.put("P1137", "Long Term Fuel Trim; Bank 1; System too Rich (VAG)");
        DTC_MAP.put("P1340", "Camshaft Position Sensor/Crankshaft Correlation (VAG)");
        DTC_MAP.put("P1423", "Secondary Air Injection; Flow too Low (Bank 1) (VAG)");
        DTC_MAP.put("P1602", "Power Supply Terminal 30: Voltage too Low - Battery Disconnected (VAG)");
        DTC_MAP.put("P1780", "Transmission Control Module Requested MIL (VAG)");

    }

    public static String dtcDescription(String code) {
        String t = DTC_MAP.get(code);
        return t != null ? t : "Ukendt/Generisk beskrivelse for " + code;
    }

    public static List<String> explainReadiness(Map<String,String> r) {
        List<String> out = new ArrayList<>();
        out.add("I/M Readiness forklaring:");
        String mil = r.getOrDefault("MIL","?");
        String count = r.getOrDefault("DTC_count","?");
        out.add("MIL: " + mil + " | Antal lagrede DTC: " + count);
        out.add("ByteB/ByteC/ByteD: rå monitorbits (afhænger af benzin/diesel).");
        out.add("Alle monitorer skal typisk være 'klar' for at bestå syn/inspection.");
        return out;
    }

    public static List<String> decodeMode05(String raw) {
        List<String> out = new ArrayList<>();
        out.add("Mode 05 (O2 tests) – rå data, sensorafhængigt.");
        out.add(raw.trim());
        out.add("Fortolkning: Sammenlign målt værdi mod grænser (sensor/varmer).");
        return out;
    }

    public static List<String> decodeMode06(String raw) {
        List<String> out = new ArrayList<>();
        out.add("Mode 06 (On-board monitorer) – rå data pr. Test ID (TID/MID).");
        out.add(raw.trim());
        out.add("Fortolkning: Værdi vs. minimum/maksimum -> PASS/FAIL.");
        return out;
    }
}
