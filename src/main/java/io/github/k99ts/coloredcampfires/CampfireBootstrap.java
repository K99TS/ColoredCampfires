package io.github.k99ts.coloredcampfires;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Objects;
import spout.server.paper.api.SpoutEvents;

public final class CampfireBootstrap implements PluginBootstrap {
    @Override
    public void bootstrap(BootstrapContext context) {
        try {
            Class.forName("spout.SpoutMarker");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("ColoredCampfires requires Spout for Paper 26.4", e);
        }

        var lifecycle = context.getLifecycleManager();
        lifecycle.registerEventHandler(LifecycleEvents.DATAPACK_DISCOVERY, event -> {
            try {
                var pack = Objects.requireNonNull(getClass().getResource("/data_pack"), "Missing campfire data pack");
                event.registrar().discoverPack(pack.toURI(), "campfires");
            } catch (IOException | URISyntaxException e) {
                throw new IllegalStateException("Could not register the campfire data pack", e);
            }
        });
        lifecycle.registerEventHandler(SpoutEvents.PLUGIN_RESOURCE_PACK_DISCOVERY,
            event -> event.register(this, context));
    }
}
