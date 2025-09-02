
package com.example.obd2;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.*;
import android.content.Intent;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private Spinner deviceSpinner;
    private Button connectBtn, disconnectBtn, readDtcsBtn, clearDtcsBtn, startLiveBtn, stopLiveBtn, sendCustomBtn, connectSimBtn;
    private TextView statusText, dtcsText, liveText, customResponse; private TextView extraOutput; private EditText wifiHost, wifiPort; private Button readFreezeBtn, readReadinessBtn, readO2Btn, readMode6Btn, readVinBtn, openGraphBtn, startLogBtn, stopLogBtn, connectWifiBtn;
    private EditText customCmdInput;

    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private BluetoothAdapter btAdapter;
    private IElm327 elm;
    private volatile boolean liveRunning = false; private CsvLogger logger;

    private final ActivityResultLauncher<String[]> permLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> refreshDeviceList()
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        DtcDecoder.init(this);

        deviceSpinner = findViewById(R.id.deviceSpinner);
        connectBtn = findViewById(R.id.connectBtn);
        disconnectBtn = findViewById(R.id.disconnectBtn);
        readDtcsBtn = findViewById(R.id.readDtcsBtn);
        clearDtcsBtn = findViewById(R.id.clearDtcsBtn);
        startLiveBtn = findViewById(R.id.startLiveBtn);
        stopLiveBtn = findViewById(R.id.stopLiveBtn);
        statusText = findViewById(R.id.statusText);
        dtcsText = findViewById(R.id.dtcsText);
        liveText = findViewById(R.id.liveText);
        customCmdInput = findViewById(R.id.customCmdInput);
        sendCustomBtn = findViewById(R.id.sendCustomBtn);
        connectSimBtn = findViewById(R.id.connectSimBtn);
        customResponse = findViewById(R.id.customResponse);

        extraOutput = findViewById(R.id.extraOutput);
        wifiHost = findViewById(R.id.wifiHost);
        wifiPort = findViewById(R.id.wifiPort);
        readFreezeBtn = findViewById(R.id.readFreezeBtn);
        readReadinessBtn = findViewById(R.id.readReadinessBtn);
        readO2Btn = findViewById(R.id.readO2Btn);
        readMode6Btn = findViewById(R.id.readMode6Btn);
        readVinBtn = findViewById(R.id.readVinBtn);
        openGraphBtn = findViewById(R.id.openGraphBtn);
        startLogBtn = findViewById(R.id.startLogBtn);
        stopLogBtn = findViewById(R.id.stopLogBtn);
        connectWifiBtn = findViewById(R.id.connectWifiBtn);

        btAdapter = BluetoothAdapter.getDefaultAdapter();
        requestBtPermissions();
        refreshDeviceList();

        connectBtn.setOnClickListener(v -> connectToSelected());
        disconnectBtn.setOnClickListener(v -> disconnect());
        readDtcsBtn.setOnClickListener(v -> readDtcs());
        clearDtcsBtn.setOnClickListener(v -> clearDtcs());
        startLiveBtn.setOnClickListener(v -> startLive());
        stopLiveBtn.setOnClickListener(v -> stopLive());
        sendCustomBtn.setOnClickListener(v -> sendCustom());
        connectSimBtn.setOnClickListener(v -> connectSim());
        readFreezeBtn.setOnClickListener(v -> readFreeze());
        readReadinessBtn.setOnClickListener(v -> readReadiness());
        readO2Btn.setOnClickListener(v -> readMode05());
        readMode6Btn.setOnClickListener(v -> readMode06());
        readVinBtn.setOnClickListener(v -> readVin());
        openGraphBtn.setOnClickListener(v -> startActivity(new Intent(this, GraphActivity.class)));
        startLogBtn.setOnClickListener(v -> startLogging());
        stopLogBtn.setOnClickListener(v -> stopLogging());
        connectWifiBtn.setOnClickListener(v -> connectWifi());
    }

    
    private void requestBtPermissions() {
        List<String> needed = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.BLUETOOTH_CONNECT);
            }
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.BLUETOOTH_SCAN);
            }
        } else {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.ACCESS_FINE_LOCATION);
            }
        }
        if (!needed.isEmpty()) {
            permLauncher.launch(needed.toArray(new String[0]));
        }
    }

private void refreshDeviceList() {
        List<String> items = new ArrayList<>();
        if (btAdapter != null && btAdapter.isEnabled()) {
            @SuppressLint("MissingPermission")
            Set<BluetoothDevice> bonded = btAdapter.getBondedDevices();
            if (bonded != null) {
                for (BluetoothDevice d : bonded) {
                    items.add(d.getName() + " (" + d.getAddress() + ")");
                }
            }
        } else {
            items.add("Bluetooth slået fra");
        }
        if (items.isEmpty()) {
            items.add("Ingen parrede enheder");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        deviceSpinner.setAdapter(adapter);
    }

    private String getSelectedMac() {
        Object sel = deviceSpinner.getSelectedItem();
        if (sel == null) return null;
        String s = sel.toString();
        int i = s.lastIndexOf('(');
        int j = s.lastIndexOf(')');
        if (i >= 0 && j > i) {
            return s.substring(i + 1, j);
        }
        return null;
    }

    private void setStatus(String text) {
        mainHandler.post(() -> statusText.setText("Status: " + text));
    }

    
    private void connectSim() {
        setStatus("Starter Sim-ECU...");
        ioExecutor.execute(() -> {
            try {
                elm = new SimElm327Client();
                elm.connect();
                elm.initialize();
                setStatus("Forbundet (Sim-ECU)");
            } catch (Exception e) {
                setStatus("Sim-ECU fejl: " + e.getMessage());
            }
        });
    }

    private void connectToSelected() {
        final String mac = getSelectedMac();
        if (mac == null) {
            Toast.makeText(this, "Vælg en parret OBD-enhed først", Toast.LENGTH_SHORT).show();
            return;
        }
        setStatus("Forbinder til " + mac + "...");
        ioExecutor.execute(() -> {
            try {
                elm = new Elm327Client(mac);
                elm.connect();
                setStatus("Forbundet");
                elm.initialize(); // ATZ/ATE0/ATS0/ATH0/ATSP0
                setStatus("Klar");
            } catch (Exception e) {
                e.printStackTrace();
                setStatus("Fejl ved forbindelse: " + e.getMessage());
            }
        });
    }

    private void disconnect() {
        ioExecutor.execute(() -> {
            try {
                if (elm != null) {
                    elm.close();
                }
                setStatus("Afbryd forbindelse");
            } catch (Exception e) {
                setStatus("Fejl: " + e.getMessage());
            }
        });
    }

    private void readDtcs() {
        ioExecutor.execute(() -> {
            if (elm == null || !elm.isConnected()) {
                setStatus("Ikke forbundet");
                return;
            }
            try {
                String raw = elm.sendObd("03");
                List<String> dtcs = PidDecoder.parseDTCs(raw);
                mainHandler.post(() -> {
                if (dtcs.isEmpty()) { dtcsText.setText("(ingen koder)"); return; }
                StringBuilder sb = new StringBuilder();
                for (String c : dtcs) sb.append(c).append(" – ").append(DtcDecoder.describe(c)).append("\n");
                dtcsText.setText(sb.toString());
            });
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> dtcsText.setText("Fejl: " + e.getMessage()));
            }
        });
    }

    private void clearDtcs() {
        ioExecutor.execute(() -> {
            if (elm == null || !elm.isConnected()) {
                setStatus("Ikke forbundet");
                return;
            }
            try {
                // Safety: confirmation would be ideal; here we just execute
                String resp = elm.sendObd("04");
                mainHandler.post(() -> Toast.makeText(this, "Slettekald sendt: " + resp, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> Toast.makeText(this, "Fejl: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private static String joinLines(List<String> lines) {
        StringBuilder sb = new StringBuilder();
        for (String s : lines) {
            sb.append(s).append("\n");
        }
        return sb.toString();
    }

    private void startLive() {
        if (liveRunning) return;
        liveRunning = true;
        ioExecutor.execute(() -> {
            if (elm == null || !elm.isConnected()) {
                setStatus("Ikke forbundet");
                liveRunning = false;
                return;
            }
            try {
                while (liveRunning) {
                    String rpmRaw = elm.sendObd("010C");
                    String spdRaw = elm.sendObd("010D");
                    String ectRaw = elm.sendObd("0105");
                    String tpsRaw = elm.sendObd("0111");
                    String mapRaw = elm.sendObd("010B");
                    String mafRaw = elm.sendObd("0110");

                                        Integer rpm = PidDecoder.parseRPM(rpmRaw);
                    Integer spd = PidDecoder.parseSpeed(spdRaw);
                    Integer ect = PidDecoder.parseTemp(ectRaw);
                    Integer tps = PidDecoder.parsePercent(tpsRaw);
                    Integer map = PidDecoder.parseMAP(mapRaw);
                    Float maf = PidDecoder.parseMAF(mafRaw);

                    final String text = "RPM: " + (rpm == null ? "-" : rpm) +
                            " | Hastighed: " + (spd == null ? "-" : spd) + " km/t" +
                            "\nKølevæske: " + (ect == null ? "-" : ect) + " °C" +
                            " | TPS: " + (tps == null ? "-" : tps) + " %" +
                            "\nMAP: " + (map == null ? "-" : map) + " kPa" +
                            " | MAF: " + (maf == null ? "-" : String.format(Locale.US, "%.2f", maf)) + " g/s";

                    mainHandler.post(() -> liveText.setText(text));

                    Thread.sleep(500);
                }
            } catch (Exception e) {
                e.printStackTrace();
                setStatus("Live stopped: " + e.getMessage());
                liveRunning = false;
            }
        });
    }

    private void stopLive() {
        liveRunning = false;
    }

    private void sendCustom() {
        final String cmd = customCmdInput.getText().toString().trim().toUpperCase(Locale.US);
        if (cmd.isEmpty()) return;
        // Safety: allow only Service 01 (live data) and 09 (vehicle info)
        if (!(cmd.startsWith("01") || cmd.startsWith("09"))) {
            Toast.makeText(this, "Af sikkerhedshensyn er kun Mode 01 og 09 tilladt her.", Toast.LENGTH_LONG).show();
            return;
        }
        ioExecutor.execute(() -> {
            if (elm == null || !elm.isConnected()) {
                setStatus("Ikke forbundet");
                return;
            }
            try {
                String resp = elm.sendObd(cmd);
                mainHandler.post(() -> customResponse.setText(resp));
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> customResponse.setText("Fejl: " + e.getMessage()));
            }
        });
    }



    private void connectWifi() {
        final String host = wifiHost.getText().toString().trim();
        final int port = Integer.parseInt(wifiPort.getText().toString().trim());
        setStatus("Forbinder Wi‑Fi " + host + ":" + port + "...");
        ioExecutor.execute(() -> {
            try {
                elm = new Elm327WifiClient(host, port);
                elm.connect();
                setStatus("Wi‑Fi forbundet");
                elm.initialize();
                setStatus("Klar (Wi‑Fi)");
            } catch (Exception e) {
                setStatus("Wi‑Fi fejl: " + e.getMessage());
            }
        });
    }

    private void startLogging() {
        ioExecutor.execute(() -> {
            try {
                logger = new CsvLogger(this);
                logger.start();
                mainHandler.post(() -> Toast.makeText(this, "CSV log startet: " + logger.getFile().getName(), Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                mainHandler.post(() -> Toast.makeText(this, "Log fejl: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void stopLogging() {
        ioExecutor.execute(() -> {
            try {
                if (logger != null) {
                    java.io.File f = logger.stop();
                    mainHandler.post(() -> Toast.makeText(this, "Log gemt: " + f.getAbsolutePath(), Toast.LENGTH_LONG).show());
                }
            } catch (Exception e) {
                mainHandler.post(() -> Toast.makeText(this, "Log stop fejl: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                logger = null;
            }
        });
    }

    private void readFreeze() {
        ioExecutor.execute(() -> {
            if (elm == null || !elm.isConnected()) { setStatus("Ikke forbundet"); return; }
            try {
                String raw = elm.sendObd("0200"); // supported freeze frames
                String raw1 = elm.sendObd("0201"); // example first frame
                java.util.List<String> lines = ObdExtras.parseFreezeFrame(raw + "\n" + raw1);
                mainHandler.post(() -> extraOutput.setText(ModeParser.formatResults(trs)));
            } catch (Exception e) {
                mainHandler.post(() -> extraOutput.setText("Fejl: " + e.getMessage()));
            }
        });
    }

    private void readReadiness() {
        ioExecutor.execute(() -> {
            if (elm == null || !elm.isConnected()) { setStatus("Ikke forbundet"); return; }
            try {
                String raw = elm.sendObd("0101");
                java.util.Map<String,String> m = ObdExtras.parseReadiness(raw);
                StringBuilder sb = new StringBuilder();
                for (java.util.Map.Entry<String,String> e : m.entrySet()) sb.append(e.getKey()).append(": ").append(e.getValue()).append("\n");
                for (String line : VAGReadOnly.explainReadiness(m)) sb.append(line).append("\n");
                final String text = sb.toString();
                mainHandler.post(() -> extraOutput.setText(text));
            } catch (Exception e) {
                mainHandler.post(() -> extraOutput.setText("Fejl: " + e.getMessage()));
            }
        });
    }

    private void readMode05() {
        ioExecutor.execute(() -> {
            if (elm == null || !elm.isConnected()) { setStatus("Ikke forbundet"); return; }
            try {
                String raw = elm.sendObd("0500"); // supported O2 tests
                java.util.List<ModeParser.TestResult> trs = ModeParser.parseMode05(raw);
                mainHandler.post(() -> extraOutput.setText(ModeParser.formatResults(trs)));
            } catch (Exception e) {
                mainHandler.post(() -> extraOutput.setText("Fejl: " + e.getMessage()));
            }
        });
    }

    private void readMode06() {
        ioExecutor.execute(() -> {
            if (elm == null || !elm.isConnected()) { setStatus("Ikke forbundet"); return; }
            try {
                String raw = elm.sendObd("0600");
                java.util.List<ModeParser.TestResult> trs = ModeParser.parseMode06(raw);
                mainHandler.post(() -> extraOutput.setText(ModeParser.formatResults(trs)));
            } catch (Exception e) {
                mainHandler.post(() -> extraOutput.setText("Fejl: " + e.getMessage()));
            }
        });
    }

    private void readVin() {
        ioExecutor.execute(() -> {
            if (elm == null || !elm.isConnected()) { setStatus("Ikke forbundet"); return; }
            try {
                String vin = elm.sendObd("0902");
                String calid = elm.sendObd("0904");
                String cvn = elm.sendObd("0906");
                java.util.Map<String,String> m = new java.util.LinkedHashMap<>();
                m.put("VIN rå", vin.trim());
                m.put("CALID rå", calid.trim());
                m.put("CVN rå", cvn.trim());
                StringBuilder sb = new StringBuilder();
                for (java.util.Map.Entry<String,String> e : m.entrySet()) sb.append(e.getKey()).append(": ").append(e.getValue()).append("\n");
                for (String line : VAGReadOnly.explainReadiness(m)) sb.append(line).append("\n");
                final String text = sb.toString();
                mainHandler.post(() -> extraOutput.setText(text));
            } catch (Exception e) {
                mainHandler.post(() -> extraOutput.setText("Fejl: " + e.getMessage()));
            }
        });
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        liveRunning = false;
        ioExecutor.shutdownNow();
        if (elm != null) {
            elm.close();
        }
    }
}
