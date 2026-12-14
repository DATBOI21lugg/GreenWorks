package css490;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import css490.ui.FactoryGame;

/** Desktop entry point. Run with the Gradle task :app:run. */
public final class App {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("GreenWorks Tycoon");
        config.setWindowedMode(1440, 900);
        config.setWindowSizeLimits(1100, 720, -1, -1);
        config.useVsync(true);
        config.setForegroundFPS(60);
        new Lwjgl3Application(new FactoryGame(), config);
    }
}
