package ru.mipt.bit.platformer.ai;

/**
 * Application. Выходной порт стратегии управления для запроса рекомендации.
 * Контракт использует словарь подсистемы рекомендаций и не зависит от сущностей и команд игры.
 */
public interface RecommendationEngine {
    Recommendation recommend(boolean targetAhead);
}
