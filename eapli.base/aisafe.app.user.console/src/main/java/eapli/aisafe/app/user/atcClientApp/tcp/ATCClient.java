package eapli.aisafe.app.user.atcClientApp.tcp;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ATCClient {
    private String host;
    private int port;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public ATCClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        this.socket = new Socket(host, port);
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    public void disconnect() throws IOException {
        if (socket != null) {
            socket.close();
        }
    }

    public void send(String message) throws IOException {
        if (message != null) {
            if (out == null) {
                throw new IOException("Client not connected");
            }

            out.println(message);
        }
    }

    public String receive() throws IOException {
        if (in == null) {
            throw new IOException("Client not connected");
        }
        String line;
        while ((line = in.readLine()) != null) {

            if (!line.trim().isEmpty()) {
                return line;
            }
        }
        return null;
    }

    public List<String> receiveList(String startMarker, String endMarker) throws IOException {
        List<String> list = new ArrayList<>();
        String line;
        

        while ((line = receive()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            if (line.equals(startMarker)) break;
            if (isErrorResponse(line)) {
                list.add(line);
                return list;
            }
        }
        
        if (line == null) return list;

        while ((line = receive()) != null) {
            String trimmed = line.trim();
            if (trimmed.equals(endMarker)) break;
            list.add(line);
        }
        return list;
    }

    public static boolean isErrorResponse(String line) {
        if (line == null) return false;
        String trimmed = line.trim().toUpperCase();
        return trimmed.startsWith("ERROR:") || trimmed.startsWith("ERROR,") || trimmed.equals("ERROR")
            || trimmed.startsWith("BAD_REQUEST:") || trimmed.startsWith("BAD_REQUEST,") || trimmed.equals("BAD_REQUEST")
            || trimmed.startsWith("SERVER_ERROR:") || trimmed.startsWith("SERVER_ERROR,") || trimmed.equals("SERVER_ERROR")
            || trimmed.startsWith("UNKNOWN_REQUEST:") || trimmed.startsWith("UNKNOWN_REQUEST,") || trimmed.equals("UNKNOWN_REQUEST");
    }

}

