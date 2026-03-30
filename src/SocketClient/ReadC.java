package SocketClient;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;

public class ReadC extends Thread {
    private BufferedReader br;

    public ReadC(Socket s) throws Exception {
        br = new BufferedReader(new InputStreamReader(s.getInputStream()));
    }

    public void run() {
        try {
            while (true) {
                System.out.println(br.readLine());
            }
        } catch (Exception e) {
            System.out.println("Connection closed");
        }
    }
}