package net.vansen.fastserverpings;

import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.vansen.fastserverpings.command.FastPingCommand;

@Mod(modid = FastServerPings.MODID, version = FastServerPings.VERSION, clientSideOnly = true)
public class FastServerPings {
    public static final String MODID = "fastserverpings";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ClientCommandHandler.instance.registerCommand(new FastPingCommand());
    }
}
