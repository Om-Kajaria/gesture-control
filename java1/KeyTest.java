package java1;
import java.awt.Robot;
import java.awt.event.KeyEvent;

public class KeyTest {
    public static void main(String[] args) throws Exception {
        Robot r = new Robot();
        System.out.println("Click on Chrome now (a tab that has history)...");
        Thread.sleep(5000);                       // 5 seconds to click Chrome
        r.keyPress(KeyEvent.VK_ALT);
        r.delay(50);
        r.keyPress(KeyEvent.VK_LEFT);
        r.delay(50);
        r.keyRelease(KeyEvent.VK_LEFT);
        r.delay(50);
        r.keyRelease(KeyEvent.VK_ALT);
        System.out.println("Done");
    }
}