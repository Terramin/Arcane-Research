package thaumicenergistics.container;

// EN: UI action IDs sent from client to server, replacing the old 1.12 enum.
// RU: Идентификаторы действий UI, отправляемых клиентом серверу, вместо старого enum из 1.12.
// EN: The *_FROM_ME / *_TO_ME values reproduce the old arcane terminal ME grid interactions.
// RU: Значения *_FROM_ME / *_TO_ME воспроизводят старые взаимодействия с сеткой ME арканого терминала.
// TODO(CONT-01B): PICKUP/SETDOWN/SPLIT/SHIFT_MOVE legacy names are kept for old packet compatibility.
// TODO(CONT-01B): старые имена PICKUP/SETDOWN/SPLIT/SHIFT_MOVE оставлены для совместимости пакетов.

public enum ActionType {
    FILL_ESSENTIA_ITEM,
    EMPTY_ESSENTIA_ITEM,
    PICKUP,
    SETDOWN,
    SPLIT,
    SHIFT_MOVE,
    AUTO_CRAFT,
    SCROLL,
    CLEAR_GRID,
    PICKUP_FROM_ME,
    SETDOWN_TO_ME,
    SPLIT_FROM_ME,
    SHIFT_FROM_ME,
    SCROLL_ME
}
