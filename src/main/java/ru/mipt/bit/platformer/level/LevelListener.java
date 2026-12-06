package ru.mipt.bit.platformer.level;

import ru.mipt.bit.platformer.entities.GameEntity;

/**
 * Application. Выходной порт уведомлений о добавлении и удалении сущностей логического уровня.
 */
public interface LevelListener {
    void entityAdded(GameEntity entity);
    void entityRemoved(GameEntity entity);
}
