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
                            if (y > prev + 0.05) { up = false; break; } // moved down noticeably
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
                            if (y < prev1 - 0.05) { down = false; break; } // moved up noticeably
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
                        if (x > prevL + 0.05) { left = false; break; }    // moved right noticeably
                        prevL = x;
                        }
                        if (gesture==null && left && frames.get(0)[0][0] - prevL > 0.1) {     // travelled left
                        gesture = new REDO();
                        }
                        // SWIPE RIGHT (x increases)  ->  UNDO
                        boolean right = true;
                        double prevR = frames.get(0)[0][0];                   // palm x in the first frame
                        for (int a = 1; a < frames.size(); a++) {
                            double x = frames.get(a)[0][0];                   // same point, next frame
                            if (x < prevR - 0.05) { right = false; break; }   // moved left noticeably
                            prevR = x;
                        }
                        if (gesture==null && right && prevR - frames.get(0)[0][0] > 0.1) {    // travelled right
                            gesture = new UNDO();
                        }
                        


                        



                        // ZOOM IN: thumb and index move apart
                        boolean spreading = true;
                        double startS = spread(frames.get(0));
                        double prevS = startS;
                        for (int a = 1; a < frames.size(); a++) {
                            double s = spread(frames.get(a));
                            if (s < prevS - 0.1) { spreading = false; break; }   // came closer noticeably
                            prevS = s;
                        }
                        
                        if (gesture == null && spreading && prevS - startS > 0.4) {
                            gesture = new ZOOM_IN();
                            System.out.println("spread start=" + startS + " end=" + prevS);
                        }

                        //ZOOM OUT
                        spreading = true;
                        startS = spread(frames.get(0));
                        prevS = startS;
                        for (int a = 1; a < frames.size(); a++) {
                            double s = spread(frames.get(a));
                            if (s > prevS + 0.1) { spreading = false; break; }   // came farther  noticeably
                            prevS = s;
                        }
                        
                        if (gesture == null && spreading && prevS - startS < -0.4) {
                            gesture = new ZOOM_OUT();
                            System.out.println("zoom-out: start=" + startS + " end=" + prevS);
                        }


                        if (gesture != null) {
                            System.out.println("Recognized: " + gesture.getClass().getSimpleName());
                            gesture.act();
                        } else {
                            System.out.println("No gesture recognized");
                        }

                    }
                    frames.clear();
                } else {
                    frames.add(parse(line));
                }
            }
            System.out.println("Python disconnected");
        }
    }
    static double spread(double[][] f) {
        double d    = Math.hypot(f[4][0] - f[8][0], f[4][1] - f[8][1]);   // thumb tip to index tip
        double palm = Math.hypot(f[0][0] - f[9][0], f[0][1] - f[9][1]);   // palm length
        return d / palm;//distance in units of palm length because u may zoom in or zoom out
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