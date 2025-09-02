
package com.example.obd2;

import android.content.Context;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CsvLogger {
    private final File file;
    private FileWriter fw;
    public CsvLogger(Context ctx) {
        File dir = ctx.getExternalFilesDir(null);
        if (dir == null) dir = ctx.getFilesDir();
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        this.file = new File(dir, "obd_log_" + ts + ".csv");
    }
    public void start() throws IOException {
        fw = new FileWriter(file, true);
        fw.write("timestamp_ms,rpm,speed_kmh,ect_c,tps_pct,map_kpa,maf_gs\n");
        fw.flush();
    }
    public void write(long t, Integer rpm, Integer spd, Integer ect, Integer tps, Integer map, Float maf) throws IOException {
        if (fw == null) return;
        fw.write(t + "," + n(rpm) + "," + n(spd) + "," + n(ect) + "," + n(tps) + "," + n(map) + "," + n(maf) + "\n");
    }
    public File stop() {
        try { if (fw != null) fw.close(); } catch (Exception ignored) {}
        return file;
    }
    private static String n(Object o) { return o == null ? "" : String.valueOf(o); }
    public File getFile() { return file; }
}
