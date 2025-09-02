
package com.example.obd2;

import android.content.Context;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * DtcDecoder:
 * - Rule-based human text for ANY DTC (P/B/C/U + generic/manufacturer + subsystem).
 * - Merges with assets/dtc_extra.json for curated texts.
 */
public class DtcDecoder {
    private static Map<String,String> EXTRA = new HashMap<>();

    public static void init(Context ctx) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(
                ctx.getAssets().open("dtc_extra.json"), StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            JSONObject jo = new JSONObject(sb.toString());
            for (String k : jo.keySet()) {
                EXTRA.put(k.toUpperCase(), jo.getString(k));
            }
        } catch (Throwable ignore) {}
    }

    public static String describe(String code) {
        if (code == null) return "";
        code = code.trim().toUpperCase();
        String ex = EXTRA.get(code);
        if (ex != null) return ex;

        if (!code.matches("^[PBCU][0-3][0-9A-F]{3}$")) {
            return "Ukendt DTC-format: " + code;
        }
        char domain = code.charAt(0);
        char generic = code.charAt(1);
        char sysHi = code.charAt(2);
        char sysLo = code.charAt(3);
        char sub = code.charAt(4);

        String domainTxt = switch (domain) {
            case 'P' -> "Powertrain (motor/gear)";
            case 'B' -> "Body (karrosseri/komfort)";
            case 'C' -> "Chassis (bremser/styring/ABS)";
            case 'U' -> "Network (kommunikation CAN/LIN)";
            default -> "Ukendt domæne";
        };
        String genTxt = (generic == '0' || generic == '2' || generic == '3')
                ? "SAE generisk/udvidet"
                : "Producent-specifik";

        String systemTxt = switch (sysHi) {
            case '0' -> "Brændstof/luftmåling";
            case '1' -> "Brændstof/luftmåling (bank)";
            case '2' -> "Indsugning/luftmåling";
            case '3' -> "Tænding/misfire";
            case '4' -> "Udstødning/emission (EGR, O2, katalysator)";
            case '5' -> "Hastighedstørrelse/ledningsnet";
            case '6' -> "Computer output / modul";
            case '7', '8', '9' -> "Transmission/gear";
            default -> "Generelt subsystem";
        };

        String approx = "DTC " + code + " – " + domainTxt + " | " + genTxt + " | " + systemTxt +
                " (detaljer kan være producent-specifikke).";
        return approx;
    }
}
