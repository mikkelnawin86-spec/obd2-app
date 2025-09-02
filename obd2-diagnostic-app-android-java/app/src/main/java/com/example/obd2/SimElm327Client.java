
package com.example.obd2;

import java.io.IOException;
import java.util.Locale;
import java.util.Random;

public class SimElm327Client implements IElm327 {
    private boolean connected = false;
    private long start = 0;
    private final Random rnd = new Random(42);

    @Override
    public void connect() throws IOException {
        connected = true;
        start = System.currentTimeMillis();
    }

    @Override
    public boolean isConnected() { return connected; }

    @Override
    public void close() { connected = false; }

    @Override
    public void initialize() throws IOException {
        // nothing
    }

    private String prompt(String s) {
        return s + "\r>";
    }

    @Override
    public String sendObd(String cmd) throws IOException {
        if (!connected) throw new IOException("Ikke forbundet");
        cmd = cmd.trim().toUpperCase(Locale.US);
        switch (cmd) {
            case "010C": { // RPM
                int rpm = 760 + (int)((System.currentTimeMillis()-start)/100 % 1200);
                int val = rpm * 4;
                int A = (val >> 8) & 0xFF, B = val & 0xFF;
                return prompt(String.format(Locale.US,"41 0C %02X %02X", A, B));
            }
            case "010D": { // speed
                int v = (int)(((System.currentTimeMillis()-start)/1000) % 120);
                return prompt(String.format(Locale.US,"41 0D %02X", v));
            }
            case "0105": { // ECT
                int c = 90;
                int val = c + 40;
                return prompt(String.format(Locale.US,"41 05 %02X", val));
            }
            case "0111": { // TPS
                int pct = 15 + rnd.nextInt(10);
                return prompt(String.format(Locale.US,"41 11 %02X", pct));
            }
            case "010B": { // MAP
                int kpa = 38 + rnd.nextInt(5);
                return prompt(String.format(Locale.US,"41 0B %02X", kpa));
            }
            case "0110": { // MAF
                int maf = 1200; // 12.00 g/s
                int A = (maf >> 8) & 0xFF, B = maf & 0xFF;
                return prompt(String.format(Locale.US,"41 10 %02X %02X", A, B));
            }
            case "0101": { // readiness
                return prompt("41 01 81 07 65 00"); // MIL on + 1 DTC, eksempel bits
            }
            case "03": { // DTCs
                // Example: one generic, one VAG-specific
                return prompt("43 01 71 01 28");
            }
            case "04": { // clear
                return prompt("44"); // acknowledge
            }
            case "0902": { // VIN (raw-ish)
                return prompt("49 02 01 57 41 55 5A 5A 5A 5A 5A 5A 5A 5A 31 32 33"); // fake
            }
            case "0904": { // CALID
                return prompt("49 04 01 41 55 44 49 31 38 54");
            }
            case "0906": { // CVN
                return prompt("49 06 01 12 34 56 78");
            }
            default:
                return prompt("NO DATA");
        }
    }

    @Override
    public String sendRaw(String cmd) throws IOException {
        return sendObd(cmd);
    }
}
