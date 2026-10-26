package fr.ichigo556.lastday;

public final class SupernovaTimeline {

    private SupernovaTimeline() {}

    // ── Prélude : animation du Time Changer ──────────────────────────────
    public static final int PRELUDE_MAIN = 80;    // animation normale (4 s)
    public static final int PRELUDE_PAUSE = 20;   // silence après "Something happened..." (1 s)
    public static final int PRELUDE_BLUE = 60;    // messages bleus (3 s)
    public static final int PRELUDE_TOTAL = PRELUDE_MAIN + PRELUDE_PAUSE + PRELUDE_BLUE;

    // ── Show dans l'espace (ticks depuis le démarrage de la musique) ─────
    public static final int START_DELAY = 10;     // marge après la téléportation

    public static final int MUSIC = 1660;         // supernova.ogg : 83 s
    public static final int TOTAL = 1720;         // 86 s : un peu plus que la musique

    // Le soleil (sprite lastday_sun.png)
    public static final int SWELL_START = 280;    // 14 s : il commence à gonfler
    public static final int COLLAPSE_START = 800; // 40 s : il prend presque tout l'écran, puis s'effondre
    public static final int COLLAPSE_END = 810;   // 0,5 s plus tard, il a disparu

    // La supernova (boule de cubes, aucune texture)
    public static final int BLAST_START = 814;    // 40,7 s : elle apparaît
    public static final int SURGE_START = 1500; // 75 s : la sphère fonce vers nous (ruée finale)
    public static final int WHITE_START = 1380;   // 69 s : l'écran commence à blanchir
    public static final int BLAST_END = 1712;     // 85,6 s : la sphère atteint sa taille finale, juste avant le TP
    public static final int WHITE_END = 1706;     // 85,3 s : blanc complet (TOTAL = 1720 : téléportation)

    public static final int BURST_TICKS = 76;   // la matière est projetée d'un seul coup (3,8 s, +2 s)
    public static final int BURST_FADE = 240;   // puis les particules s'éteignent (12 s)

}