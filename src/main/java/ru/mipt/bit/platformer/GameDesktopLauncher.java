package ru.mipt.bit.platformer;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import ru.mipt.bit.platformer.level.FileLevelProvider;
import ru.mipt.bit.platformer.level.LevelProvider;
import ru.mipt.bit.platformer.level.RandomLevelProvider;

/**
 * Infrastructure. Точка входа настольной версии, подключающая {@link Game} к оконному окружению LibGDX.
 */
public class GameDesktopLauncher {

    public static void main(String[] args) {
        LevelProvider provider = selectLevelProvider(args);
        Lwjgl3ApplicationConfiguration config =
                new Lwjgl3ApplicationConfiguration();

        // level width: 10 tiles x 128px,
        // height: 8 tiles x 128px
        config.setWindowedMode(1280, 1024);

        new Lwjgl3Application(
                new Game(provider),
                config
        );
    }

    static LevelProvider selectLevelProvider(String[] args) {
        if (args.length == 0) {
            return new RandomLevelProvider();
        }
        if (args.length == 1 && args[0].equals("file")) {
            return new FileLevelProvider("level.txt");
        }
        if (args.length == 1 && args[0].equals("random")) {
            return new RandomLevelProvider();
        }
        throw new IllegalArgumentException("Ожидается один режим уровня: random или file");
    }
}
