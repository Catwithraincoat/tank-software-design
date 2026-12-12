package ru.mipt.bit.platformer.strategy;

import ru.mipt.bit.platformer.ai.RecommendationEngine;
import ru.mipt.bit.platformer.command.*;
import ru.mipt.bit.platformer.entities.*;
import ru.mipt.bit.platformer.level.LogicalLevel;
import ru.mipt.bit.platformer.level.TargetVisibility;

import java.util.Objects;

/**
 * Application. Адаптер порта {@link TankControlStrategy} переводит ответ {@link RecommendationEngine} в команду танка.
 */
public class RecommendationTankControlStrategy implements TankControlStrategy {
    private final RecommendationEngine engine;
    private final TargetVisibility visibility;

    public RecommendationTankControlStrategy(RecommendationEngine engine,
                                             LogicalLevel level) {
        this.engine = Objects.requireNonNull(engine);
        this.visibility = new TargetVisibility(level);
    }

    @Override
    public TankCommand nextCommand(Tank tank) {
        return switch (engine.recommend(visibility.hasTargetAhead(tank))) {
            case NORTH -> new MoveTankCommand(tank, Orientation.UP);
            case WEST -> new MoveTankCommand(tank, Orientation.LEFT);
            case SOUTH -> new MoveTankCommand(tank, Orientation.DOWN);
            case EAST -> new MoveTankCommand(tank, Orientation.RIGHT);
            case FIRE -> new ShootTankCommand(tank);
            case WAIT -> NoOpTankCommand.INSTANCE;
        };
    }
}
