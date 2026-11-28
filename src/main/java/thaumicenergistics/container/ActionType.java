package thaumicenergistics.container;

// EN: UI action IDs sent from client to server, replacing the old 1.12 enum.
// RU: Идентификаторы действий UI, отправляемых клиентом серверу, вместо старого enum из 1.12.
// EN: TODO(CONT-01): add all old actions (SPLIT, SHIFT_MOVE, SCROLL, AUTO_CRAFT, CLEAR_GRID, ...).
// RU: TODO(CONT-01): добавить все старые действия (SPLIT, SHIFT_MOVE, SCROLL, AUTO_CRAFT, CLEAR_GRID...).

public enum ActionType {
    FILL_ESSENTIA_ITEM,
    EMPTY_ESSENTIA_ITEM,
    PICKUP,
    SETDOWN,
    // EN: TODO(CONT-01B): stubs below are placeholders for the not-yet-ported actions.
    // RU: TODO(CONT-01B): ниже заглушки для ещё не перенесённых действий.
    SPLIT,
    SHIFT_MOVE,
    AUTO_CRAFT,
    SCROLL,
    CLEAR_GRID
}
