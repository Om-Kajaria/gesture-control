package java1;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;

public class UNDO implements Gesture {
    private final Robot robot;

    public UNDO() {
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
        robot.keyPress(KeyEvent.VK_LEFT);     
        robot.delay(50); // back
        robot.keyRelease(KeyEvent.VK_LEFT);
        robot.delay(50);
        robot.keyRelease(KeyEvent.VK_ALT);
    }
}