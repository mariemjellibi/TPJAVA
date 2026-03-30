package SocketServer;

import java.io.*;
import java.net.Socket;

public class ClientHandler extends Thread {
    private Socket s;

    public ClientHandler(Socket s) {
        this.s = s;
    }

    @Override
    public void run() {
        try {
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(s.getInputStream()));
            PrintWriter pw = new PrintWriter(
                    s.getOutputStream(), true);

            // Ask for ID
            pw.println("envoyer votre id");

            // Read client ID
            String id = br.readLine();
            System.out.println("Client ID: " + id);
            CustomSocket cs = new CustomSocket(id,s);
            DataCleintManager.liste.add(cs);

            // Start separate threads for read/write
            new ReadS(s,id).start();
          //  new WriteS(s).start();

        } catch (Exception e) {
            System.out.println("Client disconnected");
        }
    }
}