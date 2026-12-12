package com.example.autoclicker;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;

public class CommandHandler {
    private static final String PREFIX = "~autoclicker";

    public static boolean isOurCommand(String text) {
        if (text == null) return false;
        String t = text.trim().toLowerCase();
        return t.equals(PREFIX) || t.startsWith(PREFIX + " ");
    }

    /**
     * Prints straight into the local chat GUI. This never creates a packet,
     * so every message from this mod is client-side only.
     */
    private static void msg(String s) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.ingameGUI != null) {
            mc.ingameGUI.getChatGUI().printChatMessage(
                    new ChatComponentText("\u00a77[AutoClicker] \u00a7f" + s));
        }
    }

    public static void debug(String s) {
        msg("\u00a78[debug] " + s);
    }

    private static String onOff(boolean b) {
        return b ? "\u00a7aON\u00a7f" : "\u00a7cOFF\u00a7f";
    }

    /** TRUE for enable, FALSE for disable, null if the word is neither. */
    private static Boolean parseSwitch(String s) {
        if (s.equals("enable") || s.equals("enabled") || s.equals("on")) return Boolean.TRUE;
        if (s.equals("disable") || s.equals("disabled") || s.equals("off")) return Boolean.FALSE;
        return null;
    }

    /** The number, or null if the text is not a number. */
    private static Double parseNumber(String s) {
        try {
            double d = Double.parseDouble(s);
            if (Double.isNaN(d) || Double.isInfinite(d)) return null;
            return d;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String fmt(double d) {
        return (d == Math.floor(d)) ? String.valueOf((long) d) : String.format("%.1f", d);
    }

    public static void handle(String text) {
        String[] a = text.trim().toLowerCase().split("\\s+");
        // a[0] = "~autoclicker"
        if (a.length < 2 || a[1].equals("help")) {
            help();
            return;
        }
        if (a[1].equals("status")) {
            status();
            return;
        }
        if (a[1].equals("debug")) {
            Config.debug = !Config.debug;
            msg("Debug: " + onOff(Config.debug));
            return;
        }
        if (a[1].equals("left")) {
            handleSide(a, true);
        } else if (a[1].equals("right")) {
            handleSide(a, false);
        } else {
            msg("\u00a7cUnknown option '" + a[1] + "'. Use ~autoclicker help");
        }
    }

    private static void handleSide(String[] a, boolean left) {
        String side = left ? "left" : "right";
        String name = left ? "Left clicker" : "Right clicker";
        String cmd = "~autoclicker " + side;

        if (a.length < 3) {
            msg("\u00a7cUse ~autoclicker help to see the " + side + " options.");
            return;
        }

        String sub = a[2];
        String arg = a.length >= 4 ? a[3] : null;

        Boolean sw = parseSwitch(sub);
        if (sw != null) {
            if (left) Config.leftEnabled = sw; else Config.rightEnabled = sw;
            Config.save();
            msg(name + ": " + onOff(sw));
            return;
        }

        if (sub.equals("toggle")) {
            if (left) Config.leftEnabled = !Config.leftEnabled; else Config.rightEnabled = !Config.rightEnabled;
            Config.save();
            msg(name + ": " + onOff(left ? Config.leftEnabled : Config.rightEnabled));
            return;
        }

        if (sub.equals("cps")) {
            Double n = arg == null ? null : parseNumber(arg);
            if (n == null) {
                msg("\u00a7cUsage: " + cmd + " cps <1-20>");
                return;
            }
            if (n < 1.0 || n > 20.0) {
                msg("\u00a7cCPS must be between 1 and 20.");
                return;
            }
            if (left) Config.leftCps = n; else Config.rightCps = n;
            Config.save();
            msg(name + " CPS set to \u00a7e" + fmt(n));
            return;
        }

        if (sub.equals("randomization") || sub.equals("random")) {
            String usage = "\u00a7cUsage: " + cmd + " randomization <number> | enable | disable";
            if (arg == null) {
                msg(usage);
                return;
            }
            Boolean rs = parseSwitch(arg);
            if (rs != null) {
                if (left) Config.leftRandomize = rs; else Config.rightRandomize = rs;
                Config.save();
                msg(name + " randomization: " + onOff(rs));
                return;
            }
            Double n = parseNumber(arg);
            if (n == null) {
                msg(usage);
                return;
            }
            if (n < 0.0 || n > 10.0) {
                msg("\u00a7cRandomization must be between 0 and 10.");
                return;
            }
            if (left) Config.leftRandomRange = n; else Config.rightRandomRange = n;
            Config.save();
            msg(name + " randomization set to \u00a7e+-" + fmt(n) + "\u00a7f CPS");
            return;
        }

        if (left && sub.equals("blockdelay")) {
            String usage = "\u00a7cUsage: ~autoclicker left blockdelay <ms> | enable | disable";
            if (arg == null) {
                msg(usage);
                return;
            }
            Boolean bs = parseSwitch(arg);
            if (bs != null) {
                Config.blockDelay = bs;
                Config.save();
                msg("Block delay: " + onOff(Config.blockDelay));
                return;
            }
            Double n = parseNumber(arg);
            if (n == null) {
                msg(usage);
                return;
            }
            if (n < 0.0 || n > 500.0) {
                msg("\u00a7cBlock delay must be between 0 and 500 ms.");
                return;
            }
            Config.blockDelayMs = n;
            Config.save();
            msg("Block delay set to \u00a7e" + fmt(n) + " ms");
            return;
        }

        if (left && sub.equals("mining")) {
            Boolean ms = arg == null ? null : parseSwitch(arg);
            if (ms == null) {
                msg("\u00a7cUsage: ~autoclicker left mining <enable|disable>");
                return;
            }
            Config.noHitWhileMining = ms;
            Config.save();
            msg("Not while mining: " + onOff(Config.noHitWhileMining));
            return;
        }

        if (!left && sub.equals("sword")) {
            Boolean ss = arg == null ? null : parseSwitch(arg);
            if (ss == null) {
                msg("\u00a7cUsage: ~autoclicker right sword <enable|disable>");
                return;
            }
            Config.rightNotOnSword = ss;
            Config.save();
            msg("Not on sword: " + onOff(Config.rightNotOnSword));
            return;
        }

        msg("\u00a7cUnknown " + side + " option '" + sub + "'. Use ~autoclicker help");
    }

    private static void help() {
        msg("\u00a7eLeft clicker:");
        msg("\u00a7e~autoclicker left enable\u00a7f / \u00a7edisable\u00a7f - on/off");
        msg("\u00a7e~autoclicker left cps <1-20>\u00a7f - clicks per second");
        msg("\u00a7e~autoclicker left randomization <0-10>\u00a7f - random CPS range (+-)");
        msg("\u00a7e~autoclicker left randomization enable\u00a7f / \u00a7edisable\u00a7f - randomization on/off");
        msg("\u00a7e~autoclicker left blockdelay <ms>\u00a7f - wait after releasing block (default 50)");
        msg("\u00a7e~autoclicker left blockdelay enable\u00a7f / \u00a7edisable\u00a7f - block delay on/off");
        msg("\u00a7e~autoclicker left mining enable\u00a7f / \u00a7edisable\u00a7f - no clicking while mining");
        msg("\u00a7eRight clicker:");
        msg("\u00a7e~autoclicker right enable\u00a7f / \u00a7edisable\u00a7f - on/off");
        msg("\u00a7e~autoclicker right cps <1-20>\u00a7f - clicks per second");
        msg("\u00a7e~autoclicker right randomization <0-10>\u00a7f - random CPS range (+-)");
        msg("\u00a7e~autoclicker right randomization enable\u00a7f / \u00a7edisable\u00a7f - randomization on/off");
        msg("\u00a7e~autoclicker right sword enable\u00a7f / \u00a7edisable\u00a7f - not on sword (don't right click while holding a sword)");
        msg("\u00a7e~autoclicker status\u00a7f - show current settings");
        msg("\u00a7e~autoclicker debug\u00a7f - print what each click hits (client-side)");
    }

    private static void status() {
        msg("\u00a7eLeft clicker: " + onOff(Config.leftEnabled));
        msg("CPS: \u00a7e" + fmt(Config.leftCps) + "\u00a7f | Randomization: " + onOff(Config.leftRandomize)
                + " (+-" + fmt(Config.leftRandomRange) + ")");
        msg("Block delay: " + onOff(Config.blockDelay) + " (" + fmt(Config.blockDelayMs) + " ms) | Not while mining: "
                + onOff(Config.noHitWhileMining));
        msg("\u00a7eRight clicker: " + onOff(Config.rightEnabled));
        msg("CPS: \u00a7e" + fmt(Config.rightCps) + "\u00a7f | Randomization: " + onOff(Config.rightRandomize)
                + " (+-" + fmt(Config.rightRandomRange) + ")");
        msg("Not on sword: " + onOff(Config.rightNotOnSword));
        msg("Debug: " + onOff(Config.debug));
    }
}
