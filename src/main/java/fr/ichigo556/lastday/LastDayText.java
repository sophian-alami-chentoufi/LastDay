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

    // ── Saut de la fin des temps ────────────────────────────────────────
    public static ITextComponent endSkipPrompt() {

        ITextComponent yes = new TextComponentString("[Passer]");
        yes.getStyle()
                .setColor(TextFormatting.GREEN)
                .setBold(true)
                .setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/lastdayskip yes"))
                .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        new TextComponentString("Passer directement la mort de Terre")));

        ITextComponent no = new TextComponentString("[Rester]");
        no.getStyle()
                .setColor(TextFormatting.RED)
                .setBold(true)
                .setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/lastdayskip no"))
                .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        new TextComponentString("Vivre jusqu'à la fin des temps")));

        ITextComponent line = new TextComponentString(
                TextFormatting.GRAY + "Vous avez le souvenir d'avoir déjà vécu ca... Voulez-vous passer la fin des temps ?");
        line.appendSibling(yes);
        line.appendText("  ");
        line.appendSibling(no);
        return line;
    }

    public static String endSkipAccepted() {
        return TextFormatting.GOLD + "Le temps s'effondre sur lui-même...";
    }

    public static String endSkipDeclined() {
        return TextFormatting.GRAY + "Vous choisissez d'assister à la fin.";
    }

    public static String endSkipNothing() {
        return TextFormatting.RED + "Il n'y a rien à passer pour le moment.";
    }

    // ── Easter egg : supernova ───────────────────────────────────────────
    public static String supernovaAfter() {
        return TextFormatting.GRAY + "8 milliards d'années plus tard, au-delà des confins du système solaire, le Soleil arrive a son terme...";
    }

    // ── Étoile finale (Easter egg) ───────────────────────────────────────
    public static String lastThingToSee() {
        return TextFormatting.GRAY + "" + TextFormatting.ITALIC
                + "...mais il reste peut-être une dernière chose à voir...";
    }

    public static String somethingHappened() {
        return TextFormatting.WHITE + "" + TextFormatting.ITALIC + "Quelque chose s'est produit...";
    }

    public static String skippingDaysBlue(String days) {
        return TextFormatting.BLUE + days + " jours skip...";
    }

    public static String finalStarName() {
        return TextFormatting.AQUA + "Fading Star";
    }

    public static String[] finalStarLore() {
        return new String[]{
                TextFormatting.GRAY + "La dernière lueur d'un soleil mourant.",
                TextFormatting.DARK_GRAY + "Offrez-la au Compresseur Temporelle."
        };
    }

    // ── Messages chaotiques de Last Entity ───────────────────────────────
    private static final String[] BOSS_MESSAGES = {
            "Encore !",
            "Vous ne devriez pas être ici...",
            "Je me souviens de chacun d'entre vous.",
            "Les chercheurs ont essayé, mais ont échoué... Vous avez réussi.",
            "Le temps ne vous appartient pas.",
            "Il n'est plus possible de revenir en arrière.",
            "Je n'aurais jamais dû apparaître, vous m'avez provoqué.",
            "...mais ce n'est qu'une fin inévitable",
            "Entendez-vous les horloges ?",
            "Ce n'était pas la première étoile, et ce ne sera pas la dernière...",
            "J'étais là avant les pierres.",
            "Attendez.",
            "Courez.",
            "Il observe. Il a toujours observé.",
            "Phénomène originel détecté.",
            "Arrêtez. Arrêtez. Arrêtez. Arrêtez.",
            "Vous ne pouvez pas tuer ce qui n'est pas vivant."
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
            "...le cours du temps a été manipulé...",
            "Deux minutes restantes...",
            "Rencontre : ÉCHEC",
            "Le phénomène vous accorde une chance, réessayez le lendemain...",
            "Le dernier jour est terminé.",
            "Un étrange silence règne...",
            "L'observatoire n'a pas été généré.",
            "Aucune coordonnée d'Eternal Place n'a été trouvée.",
            "Le Compresseur Temporelle a tenté de s'activer, mais a échoué.",
            "Le temps est arrivé à son terme.",
            "Le cours du temps s'est stabilisé.",
            "Le dernier cycle n'est pas encore arrivé à son terme.",
            "Un nouveau cycle a commencé.",
            "Le cours du temps ne peut pas être modifié ici.",
            "Le temps est déjà arrivé à son terme.",
            "La fin est déjà proche.",
            "La VRAI fin approche.",
            "Le temps se précipite soudainement vers sa fin inévitable...",
            "Une force étrange vous empêche d'interagir avec cette zone...",
            "Le temps revient a la normal.",
            "Le temps ralentit...",
            "Le temps s'accélère...",
            "Le temps se fige."
    };

    public static String getText(int num) {
        return textes[num];
    }

    public static String skippingDays(long days) {
        return days + " jours skip...";
    }

    public static String forgottenCoordinatesRecovered(int x, int z) {
        return TextFormatting.GRAY + "Le Déclencheur résonne...\n" +
                TextFormatting.DARK_PURPLE + "Coordonnées oubliées détectées :\n" +
                TextFormatting.GRAY + "  X : " + TextFormatting.GOLD + x +
                TextFormatting.GRAY + "  Y : " + TextFormatting.GOLD + "???" +
                TextFormatting.GRAY + "  Z : " + TextFormatting.GOLD + z;
    }

    public static String unknowCoordinatesRecovered(int x, int z) {
        return TextFormatting.DARK_AQUA + "Coordonnées inconnues détectées :\n" +
                TextFormatting.GRAY + "  X : " + TextFormatting.GOLD + x +
                TextFormatting.GRAY + "  Y : " + TextFormatting.GOLD + "???" +
                TextFormatting.GRAY + "  Z : " + TextFormatting.GOLD + z;
    }

    public static String silentForever() {
        return TextFormatting.DARK_RED +
                "LastDay est tombé dans un silence éternel.\n" +
                TextFormatting.GRAY +
                "Aucun cycle restant.";
    }
}
