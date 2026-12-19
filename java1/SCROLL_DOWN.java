package java1;

import java.awt.AWTException;
import java.awt.Robot;

public class SCROLL_DOWN implements Gesture {
    private static final int NOTCHES = 5;    // how far to scroll; tune this
    private final Robot robot;

    public SCROLL_DOWN() {
        try {
            robot = new Robot();
        } catch (AWTException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void act() {
        for (int i = 0; i < NOTCHES; i++) {
            robot.mouseWheel(1);    
            robot.delay(20);        
        }
    }
}