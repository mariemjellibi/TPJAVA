package SocketServer;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String args[]) {
        System.out.println("start server ....");

        try {
            ServerSocket server = new ServerSocket(9001);
            System.out.println("server is on");

            int nbclient = 0;

            while (nbclient < 3) {
                Socket s = server.accept(); // wait for client
                System.out.println("client accepted");

                nbclient++;

                ClientHandler ch = new ClientHandler(s);
                ch.start();
            }

            server.close(); // optional after limit reached

        } catch (IOException e) {
            System.out.println("erreur ");
        }
    }
}