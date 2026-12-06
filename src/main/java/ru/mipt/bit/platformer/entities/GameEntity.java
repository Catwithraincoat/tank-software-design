package ru.mipt.bit.platformer.entities;

import com.badlogic.gdx.math.GridPoint2;

/**
 * Domain. Общий контракт объектов логического уровня. Для координат используется тип LibGDX {@link GridPoint2}.
 * Собственный тип клетки позволил бы выполнять преобразование координат на стороне адаптеров.
 */
public interface GameEntity {
    GridPoint2 getPosition();
    void live(float tick);
}
