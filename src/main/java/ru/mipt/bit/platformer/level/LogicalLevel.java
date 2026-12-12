package ru.mipt.bit.platformer.level;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.command.TankCommand;
import ru.mipt.bit.platformer.command.GameCommand;
import ru.mipt.bit.platformer.entities.*;
import ru.mipt.bit.platformer.strategy.TankControlStrategy;

import java.util.*;
import java.util.function.Supplier;

/**
 * Организует инициализацию уровня, сбор и исполнение команд, делегирует столкновения {@link BulletCollisions}.
 * О составе сущностей сообщает через выходной порт {@link LevelListener}.
 */
public class LogicalLevel {
    private final int width;
    private final int height;
    private final FieldOccupancy occupancy;
    private final BulletCollisions collisions = new BulletCollisions(this);
    private final Set<GameEntity> entities = new LinkedHashSet<>();
    private final Set<LevelListener> listeners = new LinkedHashSet<>();

    public LogicalLevel(int width, int height) {
        occupancy = new FieldOccupancy(width, height);
        this.width = width;
        this.height = height;
    }

    /** Replays existing entities too, so initial loading also uses Observer. */
    public void addListener(LevelListener listener) {
        Objects.requireNonNull(listener);
        if (listeners.add(listener)) {
            getEntities().forEach(listener::entityAdded);
        }
    }

    public void removeListener(LevelListener listener) {
        listeners.remove(listener);
    }

    public List<GameEntity> getEntities() { return List.copyOf(entities); }
    public boolean contains(GameEntity entity) { return entities.contains(entity); }
    public boolean isBlocked(GridPoint2 position) { return occupancy.isBlocked(position); }

    public boolean isOutside(GridPoint2 position) {
        return position.x < 0 || position.y < 0
                || position.x >= width || position.y >= height;
    }

    public void initialize(LevelData data, TankControlStrategy playerStrategy,
                           Supplier<TankControlStrategy> enemyStrategies) {
        if (!entities.isEmpty()) {
            throw new IllegalStateException("Level is already initialized");
        }
        data.getTreePositions().forEach(this::addTree);
        addTank(data.getPlayerPosition(), playerStrategy);
        for (GridPoint2 position : data.getAiTankPositions()) {
            addTank(position, enemyStrategies.get());
        }
    }

    public Tree addTree(GridPoint2 position) {
        if (isBlocked(position)) {
            throw new IllegalArgumentException("Tree cell must be free");
        }
        Tree tree = new Tree(position);
        occupancy.addObstacle(position);
        register(tree);
        return tree;
    }

    public Tank addTank(GridPoint2 position, TankControlStrategy strategy) {
        return addTank(position, strategy, Tank.DEFAULT_HEALTH, Tank.DEFAULT_DAMAGE);
    }

    public Tank addTank(GridPoint2 position, TankControlStrategy strategy,
                        int health, int bulletDamage) {
        Tank tank = new Tank(this, position, strategy, health, bulletDamage);
        occupancy.addTank(position);
        register(tank);
        return tank;
    }

    public Bullet spawnBullet(Tank tank, int damage) {
        if (!contains(tank)) {
            throw new IllegalArgumentException("Shooter is not in this level");
        }
        GridPoint2 position = tank.getPosition().add(
                tank.getOrientation().getDx(), tank.getOrientation().getDy());
        Bullet bullet = new Bullet(position, tank.getOrientation(), tank, damage);
        register(bullet);
        // Adjacent tanks, trees, bullets and the edge are checked at birth.
        collisions.resolveCollision(bullet);
        return bullet;
    }

    void applyHit(Bullet bullet, GameEntity target) {
        remove(bullet);
        if (target instanceof Tank tank) {
            tank.takeDamage(bullet.getDamage());
        } else if (target instanceof Bullet) {
            remove(target);
        }
    }

    private void register(GameEntity entity) {
        entities.add(entity);
        List.copyOf(listeners).forEach(listener -> listener.entityAdded(entity));
    }

    public void remove(GameEntity entity) {
        if (!entities.remove(entity)) {
            return;
        }
        if (entity instanceof Tank tank) {
            occupancy.removeTank(tank.getPosition());
            occupancy.removeTank(tank.getDestination());
        } else if (entity instanceof Tree) {
            occupancy.removeObstacle(entity.getPosition());
        }
        List.copyOf(listeners).forEach(listener -> listener.entityRemoved(entity));
    }

    public boolean tryReserveTankMovement(GridPoint2 from, GridPoint2 to) {
        return occupancy.tryReserveTankMovement(from, to);
    }

    public void completeTankMovement(GridPoint2 from, GridPoint2 to) {
        occupancy.completeTankMovement(from, to);
    }

    /** Phase 1: collect without executing, from a stable snapshot. */
    public List<TankCommand> createCommands() {
        List<TankCommand> commands = new ArrayList<>();
        for (GameEntity entity : getEntities()) {
            if (entity instanceof Tank tank) {
                commands.add(tank.createCommand());
            }
        }
        return List.copyOf(commands);
    }

    /** Phase 2: removed receivers ignore already collected commands. */
    public void executeCommands(List<? extends GameCommand> commands) {
        commands.forEach(GameCommand::execute);
    }

    /** Phase 3: only advance logical time; never poll input or draw. */
    public void live(float tick) {
        requireValidTick(tick);
        collisions.update();
        float remaining = tick;
        while (remaining > 0f) {
            float step = collisions.nextStep(remaining);
            for (GameEntity entity : getEntities()) {
                if (contains(entity)) {
                    entity.live(step);
                }
            }
            collisions.update();
            remaining = Math.max(0f, remaining - step);
        }
    }

    public void clear() {
        getEntities().forEach(this::remove);
    }

    public static void requireValidTick(float tick) {
        if (!Float.isFinite(tick) || tick < 0f) {
            throw new IllegalArgumentException("Tick must be finite and non-negative");
        }
    }
}
