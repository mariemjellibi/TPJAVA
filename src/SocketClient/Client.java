package SocketClient;

import java.net.Socket;

public class Client {
    public static void main(String[] args) {
        System.out.println("Start client...");

        try {
            Socket s = new Socket("127.0.0.1", 9001);
            System.out.println("Connected to server");

            // Start reading and writing threads
            new ReadC(s).start();
            new WriteC(s).start();

        } catch (Exception e) {
            System.out.println("Connection error");
        }
    }
}