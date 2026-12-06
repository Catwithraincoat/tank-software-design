package ru.mipt.bit.platformer.level;

/**
 * Application. Выходной порт получения начальной расстановки для поля заданного размера.
 */
public interface LevelProvider {

    LevelData createLevel(int width, int height);
}
