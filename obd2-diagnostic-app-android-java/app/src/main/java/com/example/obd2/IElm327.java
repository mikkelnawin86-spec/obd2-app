
package com.example.obd2;

import java.io.IOException;

public interface IElm327 {
    void connect() throws IOException;
    boolean isConnected();
    void close();
    void initialize() throws IOException;
    String sendObd(String cmd) throws IOException;
    String sendRaw(String cmd) throws IOException;
}
