package com.scouter.oceansdelight.setup;

import com.mojang.logging.LogUtils;
import com.scouter.oceansdelight.blocks.ODBlocks;
import com.scouter.oceansdelight.creativetabs.ODTabs;
import com.scouter.oceansdelight.items.ODItems;
import net.neoforged.bus.api.IEventBus;
import org.slf4j.Logger;

/**
 * PORT(26.1): registration no longer reaches through ModLoadingContext - the mod
 * constructor hands us its own event bus, same pattern as the other fleet ports.
 */
public class Registration {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static void init(IEventBus modEventBus) {
        ODBlocks.BLOCKS.register(modEventBus);
        ODItems.ITEMS.register(modEventBus);
        ODTabs.TABS.register(modEventBus);
    }
}
