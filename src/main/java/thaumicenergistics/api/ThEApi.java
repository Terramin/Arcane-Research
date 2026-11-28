package thaumicenergistics.api;

// EN: API entry point. The old version used Class.forName + reflection to reach the implementation.
// RU: Точка входа API. Старая версия использовала Class.forName + reflection для доступа к реализации.
// EN: TODO(OLD-BUG-02): reflection removed — direct reference, no Class.forName.
// RU: TODO(OLD-BUG-02): reflection убран — прямая ссылка, без Class.forName.
// EN: TODO(API-13B): if a separate api-jar is ever published, restore decoupling via ServiceLoader, not reflection.
// RU: TODO(API-13B): если когда-нибудь будет отдельный api-jar, вернуть разделение через ServiceLoader, а не reflection.

public final class ThEApi {
    private ThEApi() {
    }

    public static IThEApi instance() {
        return thaumicenergistics.ThaumicEnergisticsApi.INSTANCE;
    }
}
