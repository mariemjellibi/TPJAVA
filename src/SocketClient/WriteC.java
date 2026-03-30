package SocketClient;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class WriteC extends Thread {
    private PrintWriter pw;

    public WriteC(Socket s) throws Exception {
        pw = new PrintWriter(s.getOutputStream());
    }

    public void run() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            pw.println(sc.nextLine());
            pw.flush();
        }
    }
}