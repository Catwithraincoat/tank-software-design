package ru.mipt.bit.platformer.input;

import ru.mipt.bit.platformer.entities.Orientation;

/**
 * Application. Выходной порт опроса ввода. Возвращает игровые действия в терминах направления, стрельбы и видимости индикаторов.
 */
public interface InputController {

    Orientation getPressedOrientation();

    default boolean isShootPressed() {
        return false;
    }

    default boolean isHealthTogglePressed() {
        return false;
    }
}
