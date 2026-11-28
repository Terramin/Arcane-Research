package thaumicenergistics.api;

// EN: API entry point. The old version used Class.forName + reflection to reach the implementation.
// RU: Точка входа API. Старая версия использовала Class.forName + reflection для доступа к реализации.

public final class ThEApi {
    private ThEApi() {
    }

    public static IThEApi instance() {
        return thaumicenergistics.ThaumicEnergisticsApi.INSTANCE;
    }
}
