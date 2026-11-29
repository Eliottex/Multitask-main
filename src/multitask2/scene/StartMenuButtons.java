package multitask2.scene;

import java.awt.Rectangle;

public final class StartMenuButtons {

    private StartMenuButtons() {
        throw new AssertionError();
    }

    public static Rectangle play(int width, int height) {
        return new Rectangle(width / 3 - 100, height / 2, 200, 40);
    }

    public static Rectangle quit(int width, int height) {
        return new Rectangle(2 * width / 3 - 100, height / 2, 200, 40);
    }
}