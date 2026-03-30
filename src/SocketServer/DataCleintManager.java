package SocketServer;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class DataCleintManager {
    public static ArrayList<CustomSocket> liste = new ArrayList<>();

    // broadcast message to all clients but you need to remove the sender
    public static void diffuserMsg(String msg, String senderId) {


        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());


        String finalMsg = "[" + time + "] " + senderId + ": " + msg;

        for (CustomSocket cs : liste) {


            if (cs.id.equals(senderId)) continue;

            cs.pw.println(finalMsg);
        }


        System.out.println(finalMsg);
    }
}