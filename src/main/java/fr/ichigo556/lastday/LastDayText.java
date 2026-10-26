    package fr.ichigo556.lastday;

import net.minecraft.util.text.TextFormatting;
import java.util.Random;
import net.minecraft.util.text.event.HoverEvent;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.ITextComponent;

public final class LastDayText {

// ── Commandes ────────────────────────────────────────────────────────
    public static String commandUsage() {
        return "Usage: /lastday <setLastDayTime|setLoop|supernova|getFinalStar>";
    }

    public static String commandUsageTime() {
        return "Usage: /lastday setLastDayTime <number> between 0 - 23999";
    }

    public static String commandUsageLoop() {
        return "Usage: /lastday setLoop <number> between 0 - 5";
    }

    public static String commandTimeSet(int time) {
        return "LastDay time was set to " + time;
    }

    public static String commandLoopSet(int loop) {
        return "LastDay loop was set to " + loop;
    }


    public static String commandSupernovaBusy() {
        return TextFormatting.RED + "The show is already running.";
    }

    public static String commandUnknown() {
        return "Unknown argument.";
    }

    // ── Skip de la fin des temps ─────────────────────────────────────────
    public static ITextComponent endSkipPrompt() {

        ITextComponent yes = new TextComponentString("[Skip]");
        yes.getStyle()
                .setColor(TextFormatting.GREEN)
                .setBold(true)
                .setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/lastdayskip yes"))
                .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        new TextComponentString("Skip straight to the end of time")));

        ITextComponent no = new TextComponentString("[Stay]");
        no.getStyle()
                .setColor(TextFormatting.RED)
                .setBold(true)
                .setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/lastdayskip no"))
                .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        new TextComponentString("Live through the end of time")));

        ITextComponent line = new TextComponentString(
                TextFormatting.GRAY + "You remember having seen this before. Do you want to skip it?");
        line.appendSibling(yes);
        line.appendText("  ");
        line.appendSibling(no);
        return line;
    }

    public static String endSkipAccepted() {
        return TextFormatting.GOLD + "Time collapses upon itself... the end is already here.";
    }

    public static String endSkipDeclined() {
        return TextFormatting.GRAY + "You choose to witness the end.";
    }

    public static String endSkipNothing() {
        return TextFormatting.RED + "There is nothing to skip right now.";
    }

    // ── Easter egg : supernova ───────────────────────────────────────────
    public static String supernovaAfter() {
        return TextFormatting.GRAY + "8 billion years later, beyond the edge of the solar system, the silence is absolute.";
    }

    // ── Étoile finale (Easter egg) ───────────────────────────────────────
    public static String lastThingToSee() {
        return TextFormatting.GRAY + "" + TextFormatting.ITALIC
                + "...but perhaps there is one last thing left to see...";
    }

    public static String somethingHappened() {
        return TextFormatting.WHITE + "" + TextFormatting.ITALIC + "Something happened...";
    }

    public static String skippingDaysBlue(String days) {
        return TextFormatting.BLUE + "Skipping " + days + " days...";
    }

    public static String finalStarName() {
        return TextFormatting.AQUA + "Fading Star";
    }

    public static String[] finalStarLore() {
        return new String[]{
                TextFormatting.GRAY + "The last light of a dying sun.",
                TextFormatting.DARK_GRAY + "Offer it to the Time Changer."
        };
    }

    // ── Messages chaotiques de Last Entity ───────────────────────────────
    private static final String[] BOSS_MESSAGES = {
            "Again !",
            "You should not be here...",
            "I remember every one of you.",
            "The researchers tried, but failed... You succeeded.",
            "Time is not yours.",
            "Going back is no longer possible",
            "I should never have appeared; you provoked me.",
            "...but it is merely an inevitable end",
            "Do you hear the clocks?",
            "It was never the first star, and it won’t be the last...",
            "I was here before the stones.",
            "Wait.",
            "Run.",
            "It watches. It has always watched.",
            "Original phenomenon detected.",
            "Stop. Stop. Stop. Stop.",
            "You cannot kill what is not alive."
    };

    private static final TextFormatting[] BOSS_COLORS = {
            TextFormatting.DARK_RED, TextFormatting.RED, TextFormatting.DARK_PURPLE,
            TextFormatting.LIGHT_PURPLE, TextFormatting.GRAY, TextFormatting.DARK_GRAY,
            TextFormatting.WHITE, TextFormatting.BLUE
    };

    private static final String GLITCH = "#@&%$?!/\\|<>~^*";

    public static String bossChaos(Random rand) {

        String text = BOSS_MESSAGES[rand.nextInt(BOSS_MESSAGES.length)];

        // Parfois, des lettres sont remplacées par des symboles
        if (rand.nextInt(3) == 0) {
            char[] c = text.toCharArray();
            for (int i = 0; i < c.length; i++) {
                if (c[i] != ' ' && rand.nextInt(5) == 0) {
                    c[i] = GLITCH.charAt(rand.nextInt(GLITCH.length()));
                }
            }
            text = new String(c);
        }

        if (rand.nextInt(6) == 0)
            text = text.toUpperCase();

        StringBuilder sb = new StringBuilder();
        sb.append(BOSS_COLORS[rand.nextInt(BOSS_COLORS.length)]);

        if (rand.nextInt(3) == 0) sb.append(TextFormatting.ITALIC);
        if (rand.nextInt(5) == 0) sb.append(TextFormatting.BOLD);

        // Parfois, la fin du message devient illisible
        if (rand.nextInt(4) == 0) {
            int cut = rand.nextInt(text.length());
            sb.append(text, 0, cut).append(TextFormatting.OBFUSCATED).append(text, cut, text.length());
        } else {
            sb.append(text);
        }

        return sb.toString();
    }
    

        private static final String[] textes = new String[]{
                "...the flow of time has been manipulated...",
                "Two Minutes Remaining...",
                "Encounter : FAILURE",
                "The phenomenon gives you a chance, try again the next day...",
                "The last day has ended.",
                "A strange silence reigns...",
                "Observatory not generated.",
                "No Eternal Place coordinates were found.",
                "The Time Changer tried to activate but failed.",
                "Time has come to an end.",
                "The flow of time has stabilized.",
                "The last cycle has not yet reached its end.",
                "A new cycle has begun.",
                "The flow of time cannot be altered here.",
                "Time has already come to an end.",
                "The end is already near.",
                "The TRUE end incoming",
                "Time suddenly rushes toward its inevitable end...",
                "A strange force prevents you from interacting with the area...",
                "Time returns to normal.",
                "Time slows down...",
                "Time accelerates...",
                "Time freezes."
        };

        public static String getText(int num){
            return textes[num];
        }


        public static String skippingDays(long days){
            return "Skipping " + days + " days...";
        }

        public static String forgottenCoordinatesRecovered(int x, int z){

            return TextFormatting.GRAY + "The Triggerer resonates...\n" +
                    TextFormatting.DARK_PURPLE+ "Forgotten coordinates recovered:\n"+
                    TextFormatting.GRAY + "  X: " +TextFormatting.GOLD + x +
                    TextFormatting.GRAY + "  Y: " +TextFormatting.GOLD + "???" +
                    TextFormatting.GRAY + "  Z: " +TextFormatting.GOLD + z;

        }

        public static String unknowCoordinatesRecovered(int x, int z){

            return TextFormatting.DARK_AQUA + "Unknown coordinates detected:\n" +
                    TextFormatting.GRAY + "  X: " + TextFormatting.GOLD + x +
                    TextFormatting.GRAY + "  Y: " + TextFormatting.GOLD + "???" +
                    TextFormatting.GRAY + "  Z: " + TextFormatting.GOLD + z;
        }

        public static String silentForever(){
            return TextFormatting.DARK_RED +
                    "Last Day has fallen silent forever.\n" +
                    TextFormatting.GRAY +
                    "No cycle remains to awaken.";
        }

    }