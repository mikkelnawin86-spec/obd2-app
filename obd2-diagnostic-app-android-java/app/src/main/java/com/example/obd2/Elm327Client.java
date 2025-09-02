
package com.example.obd2;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class Elm327Client implements IElm327 {
    private static final String TAG = "Elm327Client";
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private final String mac;
    private BluetoothSocket socket;
    private InputStream in;
    private OutputStream out;

    public Elm327Client(String mac) {
        this.mac = mac;
    }

    @SuppressLint("MissingPermission")
    public void connect() throws IOException {
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter == null || !adapter.isEnabled()) {
            throw new IOException("Bluetooth ikke tilgængelig/aktiveret");
        }
        BluetoothDevice dev = adapter.getRemoteDevice(mac);
        socket = dev.createRfcommSocketToServiceRecord(SPP_UUID);
        socket.connect();
        in = socket.getInputStream();
        out = socket.getOutputStream();
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected();
    }

    public void close() {
        try { if (in != null) in.close(); } catch (Exception ignored) {}
        try { if (out != null) out.close(); } catch (Exception ignored) {}
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
    }

    public void initialize() throws IOException, InterruptedException {
        sendRaw("ATZ");
        sleep(800);
        sendRaw("ATE0"); // echo off
        sendRaw("ATL0"); // linefeeds off
        sendRaw("ATS0"); // spaces off
        sendRaw("ATH0"); // headers off
        sendRaw("ATSP0"); // auto protocol
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    public synchronized String sendObd(String cmd) throws IOException {
        String raw = sendRaw(cmd);
        // Clean up common ELM noise
        raw = raw.replaceAll("SEARCHING\\.{3}", "");
        raw = raw.replaceAll("\\r", "");
        raw = raw.replaceAll("\\s+>", ">");
        return raw;
    }

    public synchronized String sendRaw(String cmd) throws IOException {
        if (!isConnected()) throw new IOException("Ikke forbundet");
        String full = cmd.trim() + "\r";
        out.write(full.getBytes(StandardCharsets.US_ASCII));
        out.flush();
        return readUntilPrompt();
    }

    private String readUntilPrompt() throws IOException {
        StringBuilder sb = new StringBuilder();
        int b;
        while ((b = in.read()) != -1) {
            char c = (char) b;
            sb.append(c);
            if (c == '>') break;
        }
        return sb.toString();
    }
}
