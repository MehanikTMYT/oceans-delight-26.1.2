package com.scouter.oceansdelight;

import com.mojang.logging.LogUtils;
import com.scouter.oceansdelight.setup.Registration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

import java.util.Locale;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(OceansDelight.MODID)
public class OceansDelight
{
    public static final String MODID = "oceansdelight";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public OceansDelight(IEventBus modEventBus, ModContainer modContainer)
    {
        Registration.init(modEventBus);
    }

    public static Identifier prefix(String name) {
        return Identifier.fromNamespaceAndPath(MODID, name.toLowerCase(Locale.ROOT));
    }
}
