package SocketServer;

import java.io.PrintWriter;
import java.net.Socket;

public class CustomSocket {
    String id;
    Socket s;
    PrintWriter pw;

    public CustomSocket(String id, Socket s) throws Exception {
        this.id = id;
        this.s = s;
        this.pw = new PrintWriter(s.getOutputStream(), true);
    }
}