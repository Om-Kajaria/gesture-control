package java1;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;

public class ZOOM_OUT implements Gesture {
    private static final int NOTCHES = 3;     // zoom steps per gesture
    private final Robot robot;

    public ZOOM_OUT() {
        try {
            robot = new Robot();
        } catch (AWTException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void act() {
        robot.keyPress(KeyEvent.VK_CONTROL);
        robot.delay(50);
        for (int i = 0; i < NOTCHES; i++) {
            robot.mouseWheel(1);             // wheel down while Ctrl is held = zoom out
            robot.delay(30);
        }
        robot.keyRelease(KeyEvent.VK_CONTROL);
    }
}