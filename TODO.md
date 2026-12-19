# TODO

## GhostItem: альфа в 26.4

- **Сделано**: альфа восстановлена через `GhostCollector` — квады переотправляются с translucent item render type, тинт `0.85/0.72/1.0` и альфа сохраняются.
- **Осталось**: предметы со special renderer (`chest`, `banner`, `shield`, `shulker` и т.п.) идут через делегат и остаются непрозрачными; строгий аддитивный blend 1.20.1 заменён на translucent (OIT-совместимый вариант).
