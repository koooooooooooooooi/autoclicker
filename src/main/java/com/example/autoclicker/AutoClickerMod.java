package com.example.autoclicker;

import io.netty.channel.ChannelPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

import java.util.Random;

@Mod(modid = AutoClickerMod.MODID, name = "QuickRender", version = "2.1",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class AutoClickerMod {
    public static final String MODID = "simpleautoclicker";
    private static final String HANDLER_NAME = "autoclicker_cmd";

    private final Minecraft mc = Minecraft.getMinecraft();
    private final Random random = new Random();

    private long nextLeftClick = 0L;
    private long nextRightClick = 0L;
    private int ticksSinceBlock = 100;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Config.load(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    // ---- Command hook: "~autoclicker ..." chat is swallowed before it can reach the server ----

    private void installHook(ChannelPipeline pipeline) {
        if (pipeline.get(HANDLER_NAME) != null) return;
        if (pipeline.get("packet_handler") != null) {
            pipeline.addBefore("packet_handler", HANDLER_NAME, new ChatInterceptor());
        } else {
            pipeline.addLast(HANDLER_NAME, new ChatInterceptor());
        }
    }

    @SubscribeEvent
    public void onConnect(FMLNetworkEvent.ClientConnectedToServerEvent event) {
        try {
            installHook(event.manager.channel().pipeline());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Safety net: make sure the hook is still installed every tick
    private void ensureHook() {
        try {
            NetHandlerPlayClient handler = mc.getNetHandler();
            if (handler != null) installHook(handler.getNetworkManager().channel().pipeline());
        } catch (Exception ignored) {
        }
    }

    // ---- Helpers ----

    private double rollCps(double cps, boolean randomize, double range) {
        if (randomize) {
            cps += (random.nextDouble() * 2.0 - 1.0) * range;
        }
        if (cps < 1.0) cps = 1.0;
        if (cps > 25.0) cps = 25.0;
        return cps;
    }

    private boolean holdingSword() {
        ItemStack held = mc.thePlayer.getHeldItem();
        return held != null && held.getItem() instanceof ItemSword;
    }

    // START phase = pre-tick: the click is queued before the game processes this tick's input/update
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        if (mc.thePlayer == null || mc.theWorld == null) {
            ticksSinceBlock = 100;
            return;
        }

        ensureHook();

        // Blocking = holding a sword and right click held / sword in use
        boolean blocking = holdingSword()
                && (mc.gameSettings.keyBindUseItem.isKeyDown() || mc.thePlayer.isUsingItem());

        if (blocking) {
            ticksSinceBlock = 0;
        } else if (ticksSinceBlock < 100) {
            ticksSinceBlock++;
        }

        if (mc.currentScreen != null || !mc.inGameHasFocus) return;

        long now = System.currentTimeMillis();
        tickLeft(now, blocking);
        tickRight(now);
    }

    private void tickLeft(long now, boolean blocking) {
        if (!Config.leftEnabled) return;
        if (!mc.gameSettings.keyBindAttack.isKeyDown()) return;

        // Never click while blocking
        if (blocking) return;

        // Never click on the tick the block is released (packet order)
        if (ticksSinceBlock <= 1) return;

        // Delay after releasing block (counted in ticks so it never lands on the release tick)
        if (Config.blockDelay) {
            int delayTicks = Math.max(1, (int) Math.ceil(Config.blockDelayMs / 50.0));
            if (ticksSinceBlock <= delayTicks) return;
        }

        // Stop clicking entirely while looking at a block (mining)
        if (Config.noHitWhileMining && mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            return;
        }

        if (now < nextLeftClick) return;

        KeyBinding.onTick(mc.gameSettings.keyBindAttack.getKeyCode());

        // Debug: show what this click is aimed at (client-side chat only)
        if (Config.debug) {
            MovingObjectPosition o = mc.objectMouseOver;
            String t = (o == null) ? "null" : o.typeOfHit.toString();
            String extra = (o != null && o.entityHit != null)
                    ? " resistTime=" + o.entityHit.hurtResistantTime : "";
            CommandHandler.debug(t + extra);
        }

        long delay = (long) (1000.0 / rollCps(Config.leftCps, Config.leftRandomize, Config.leftRandomRange));
        nextLeftClick = schedule(nextLeftClick, now, delay);
    }

    private void tickRight(long now) {
        if (!Config.rightEnabled) return;
        if (!mc.gameSettings.keyBindUseItem.isKeyDown()) return;

        // Not on sword
        if (Config.rightNotOnSword && holdingSword()) return;

        // Don't interfere with an item that is already being used (eating, bow, etc.)
        if (mc.thePlayer.isUsingItem()) return;

        if (now < nextRightClick) return;

        KeyBinding.onTick(mc.gameSettings.keyBindUseItem.getKeyCode());

        long delay = (long) (1000.0 / rollCps(Config.rightCps, Config.rightRandomize, Config.rightRandomRange));
        nextRightClick = schedule(nextRightClick, now, delay);
    }

    // Ticks run every ~50ms, so carry over the overshoot to keep the average CPS accurate
    private long schedule(long previousNext, long now, long delay) {
        if (previousNext > 0L && now - previousNext < 50L) {
            return previousNext + delay;
        }
        return now + delay;
    }
}
