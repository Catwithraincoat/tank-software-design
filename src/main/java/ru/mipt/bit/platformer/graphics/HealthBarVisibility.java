package ru.mipt.bit.platformer.graphics;

/**
 * Infrastructure. Хранит общий для графических представлений признак видимости индикаторов здоровья.
 */
public class HealthBarVisibility {

    private boolean visible;

    public boolean isVisible() {
        return visible;
    }

    public void toggle() {
        visible = !visible;
    }
}
