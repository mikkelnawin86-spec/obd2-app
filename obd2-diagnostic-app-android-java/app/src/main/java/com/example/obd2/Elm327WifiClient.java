
package com.example.obd2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Elm327WifiClient implements IElm327 {
    private final String host;
    private final int port;
    private Socket socket;
    private InputStream in;
    private OutputStream out;

    public Elm327WifiClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public void connect() throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 4000);
        in = socket.getInputStream();
        out = socket.getOutputStream();
    }

    @Override
    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    @Override
    public void close() {
        try { if (in != null) in.close(); } catch (Exception ignored) {}
        try { if (out != null) out.close(); } catch (Exception ignored) {}
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
    }

    @Override
    public void initialize() throws IOException {
        sendRaw("ATZ");
        sleep(800);
        sendRaw("ATE0");
        sendRaw("ATL0");
        sendRaw("ATS0");
        sendRaw("ATH0");
        sendRaw("ATSP0");
    }

    private static void sleep(long ms) { try { Thread.sleep(ms); } catch (InterruptedException ignored) {} }

    @Override
    public synchronized String sendObd(String cmd) throws IOException {
        String raw = sendRaw(cmd);
        raw = raw.replaceAll("SEARCHING\\.{3}", "");
        raw = raw.replaceAll("\\r", "");
        raw = raw.replaceAll("\\s+>", ">");
        return raw;
    }

    @Override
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
