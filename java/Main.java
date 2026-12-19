package java;
import java.io.*;
import java.net.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(5000)) {        
            System.out.println("Waiting for Python...");
            Socket socket = server.accept();                        
            System.out.println("Python connected");

            BufferedReader in = new BufferedReader(                
                    new InputStreamReader(socket.getInputStream()));

            List<double[][]> frames = new ArrayList<>();
            String line;
            while ((line = in.readLine()) != null) {                
                if (line.equals("END")) {
                    // gesture finished: use "frames" here
                    frames.clear();                                 
                } else {
                    frames.add(parse(line));
                }
            }
            System.out.println("Python disconnected");
        }
    }

    static double[][] parse(String line) {
        String[] p = line.split(",");                               
        double[][] pts = new double[21][3];
        for (int i = 0; i < 21; i++)
            for (int j = 0; j < 3; j++)
                pts[i][j] = Double.parseDouble(p[i * 3 + j]);        
        return pts;
    }
}