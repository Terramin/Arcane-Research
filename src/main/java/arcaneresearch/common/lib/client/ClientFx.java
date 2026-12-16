package arcaneresearch.common.lib.client;









public final class ClientFx {

    private static IClientFxHandler handler = new IClientFxHandler() {
    };

    private ClientFx() {
    }

    public static IClientFxHandler get() {
        return handler;
    }

    public static void install(IClientFxHandler newHandler) {
        handler = newHandler == null ? new IClientFxHandler() {
        } : newHandler;
    }
}
