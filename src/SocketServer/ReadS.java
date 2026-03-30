package SocketServer;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;

public class ReadS extends Thread {
    private BufferedReader br;

    private String clientId;

    public ReadS(Socket s, String clientId) throws Exception {
        this.clientId = clientId;
        br = new BufferedReader(new InputStreamReader(s.getInputStream()));
    }

    public void run() {
        try {
            String msg;
            while ((msg = br.readLine()) != null) {
                DataCleintManager.diffuserMsg(msg, clientId);
            }
        } catch (Exception e) {
            System.out.println("Client disconnected: " + clientId);
        }
    }
}