    package fr.ichigo556.lastday;

import net.minecraft.util.text.TextFormatting;

public final class LastDayText {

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
