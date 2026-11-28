package thaumicenergistics.container;

// EN: UI action IDs sent from client to server, replacing the old 1.12 enum.
// RU: Идентификаторы действий UI, отправляемых клиентом серверу, вместо старого enum из 1.12.

public enum ActionType {
    FILL_ESSENTIA_ITEM,
    EMPTY_ESSENTIA_ITEM,
    PICKUP,
    SETDOWN,
    SPLIT,
    SHIFT_MOVE,
    AUTO_CRAFT,
    SCROLL,
    CLEAR_GRID
}
