package kacov.easyentityinfo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class EasyEntityInfo implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EasyEntityInfoConfig.load();

        HudRenderCallback.EVENT.register(EntityInfoHud::render);

        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) ->
                        EasyEntityInfoCommand.register(dispatcher)
        );
    }
}
