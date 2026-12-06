package ru.mipt.bit.platformer.graphics;

import ru.mipt.bit.platformer.entities.GameEntity;

/**
 * Infrastructure. Внутренний контракт фабрики, которая подбирает представление для сущности уровня.
 */
public interface EntityViewFactory {
    EntityView create(GameEntity entity);
    default void dispose() { }
}
