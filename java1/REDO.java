package java1;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;

public class REDO implements Gesture {
    private final Robot robot;

    public REDO() {
        try {
            robot = new Robot();
        } catch (AWTException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void act() {
        robot.keyPress(KeyEvent.VK_ALT);
        robot.delay(50);
        robot.keyPress(KeyEvent.VK_RIGHT);     
        robot.delay(50); // FRONT 
        robot.keyRelease(KeyEvent.VK_RIGHT);
        robot.delay(50);
        robot.keyRelease(KeyEvent.VK_ALT);
    }   
}