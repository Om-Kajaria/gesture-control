package java1;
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
                    // gesture finished: check it, THEN clear
                    Gesture gesture=null;
                    if (frames.size() > 1) {
                        //SCROLL DOWN
                        boolean up = true;
                        double prev = frames.get(0)[0][1];              // palm y in the first frame
                        for (int a = 1; a < frames.size(); a++) {
                            double y = frames.get(a)[0][1];             // same point, next frame
                            if (y > prev + 0.01) { up = false; break; } // moved down noticeably
                            prev = y;
                        }
                        if (gesture==null && up && frames.get(0)[0][1] - prev > 0.15) { // and actually travelled up
                            gesture=new SCROLL_DOWN();     // real action goes here later
                        } 



                        //SCROLL UP
                        boolean down = true;
                        double prev1 = frames.get(0)[0][1];              // palm y in the first frame
                        for (int a = 1; a < frames.size(); a++) {
                            double y = frames.get(a)[0][1];             // same point, next frame
                            if (y < prev1 - 0.01) { down = false; break; } // moved up noticeably
                            prev1 = y;
                        }
                        if (gesture==null && down && frames.get(0)[0][1] - prev1 < -0.15) { // and actually travelled up
                            gesture=new SCROLL_UP();     // real action goes here later
                        } 

                        //REDO
                        boolean left = true;
                        double prevL = frames.get(0)[0][0];                   // palm x in the first frame
                        for (int a = 1; a < frames.size(); a++) {
                        double x = frames.get(a)[0][0];                   // same point, next frame
                        if (x > prevL + 0.01) { left = false; break; }    // moved right noticeably
                        prevL = x;
                        }
                        if (gesture==null && left && frames.get(0)[0][0] - prevL > 0.15) {     // travelled left
                        gesture = new REDO();
                        }
                        // SWIPE RIGHT (x increases)  ->  UNDO
                        boolean right = true;
                        double prevR = frames.get(0)[0][0];                   // palm x in the first frame
                        for (int a = 1; a < frames.size(); a++) {
                            double x = frames.get(a)[0][0];                   // same point, next frame
                            if (x < prevR - 0.01) { right = false; break; }   // moved left noticeably
                            prevR = x;
                        }
                        if (gesture==null && right && prevR - frames.get(0)[0][0] > 0.15) {    // travelled right
                            gesture = new UNDO();
                        }
                        if (gesture != null) {
                            System.out.println("Recognized: " + gesture.getClass().getSimpleName());
                            gesture.act();
                        } else {
                            System.out.println("No gesture recognized");
                        }


                        //ZOOM IN
                        
                    }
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