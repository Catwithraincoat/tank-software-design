package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.g2d.Batch;

/**
 * Infrastructure. Внутренний контракт графического адаптера для отображения одной сущности.
 */
public interface EntityView {
    void render(Batch batch);
    void dispose();
}
