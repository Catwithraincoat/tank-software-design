package ru.mipt.bit.platformer.command;

/**
 * Application. Представляет решение пропустить действие танка в текущем такте.
 */
public enum NoOpTankCommand implements TankCommand {

    INSTANCE;

    @Override
    public void execute() {
        // Intentionally does nothing.
    }
}
