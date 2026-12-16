package net.vansen.fastserverpings.command;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.vansen.fastserverpings.cache.FastPingCache;
import net.vansen.fastserverpings.metrics.PingAvgMetrics;
import net.vansen.fastserverpings.pipeline.FastPing;
import net.vansen.fastserverpings.pipeline.status.Status;
import net.vansen.fastserverpings.pipeline.status.StatusType;
import net.vansen.fastserverpings.servers.PresetServers;

import java.util.Collections;
import java.util.List;

public class FastPingCommand extends CommandBase {
    private final FastPing fastPing = new FastPing();
    private final FastPingCache cache = new FastPingCache(5000L);
    private final PingAvgMetrics metrics = new PingAvgMetrics(20);

    @Override
    public String getCommandName() {
        return "fastping";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/fastping <address[:port] | preset | stats | clear>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "hypixel", "local", "stats", "clear");
        }
        return Collections.emptyList();
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length == 0) {
            sender.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Usage: " + getCommandUsage(sender)));
            return;
        }

        String sub = args[0].toLowerCase();
        if ("clear".equals(sub)) {
            cache.clear();
            metrics.reset();
            sender.addChatMessage(new ChatComponentText(EnumChatFormatting.GREEN + "Cleared ping cache and metrics."));
            return;
        }

        if ("stats".equals(sub)) {
            double avg = metrics.getAverageMs();
            String avgText = avg < 0 ? "N/A" : String.format("%.1f ms", avg);
            sender.addChatMessage(new ChatComponentText(
                    EnumChatFormatting.AQUA + "FastServerPings Stats: " +
                            EnumChatFormatting.WHITE + "Avg=" + avgText + " | Total=" + metrics.getTotalPings()
            ));
            return;
        }

        String target = PresetServers.resolveAlias(args[0]);
        Status cached = cache.get(target);
        if (cached != null) {
            sender.addChatMessage(new ChatComponentText(
                    EnumChatFormatting.YELLOW + "[Cached] " + cached.getAddress() + " -> " + cached.getPingMs() + " ms"
            ));
            return;
        }

        fastPing.ping(target).thenAccept(status -> Minecraft.getMinecraft().addScheduledTask(() -> {
            if (status.getType() == StatusType.ONLINE) {
                cache.put(target, status);
                metrics.record(status.getPingMs());
                sender.addChatMessage(new ChatComponentText(
                        EnumChatFormatting.GREEN + "[Online] " + status.getAddress() + " -> " + status.getPingMs() + " ms"
                ));
            } else {
                sender.addChatMessage(new ChatComponentText(
                        EnumChatFormatting.RED + "[Offline] " + status.getAddress() + " (" + status.getDetail() + ")"
                ));
            }
        }));
    }
}
