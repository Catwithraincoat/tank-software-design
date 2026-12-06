package ru.mipt.bit.platformer.strategy;

import ru.mipt.bit.platformer.command.TankCommand;
import ru.mipt.bit.platformer.entities.Tank;

/**
 * Domain. Выходной порт, через который танк запрашивает следующее действие.
 * Возвращаемый {@link TankCommand} связывает этот контракт со слоем Application.
 */
public interface TankControlStrategy {

    TankCommand nextCommand(Tank tank);
}
