package main;

/**
 * KillTracker — singleton care numara kills-urile lui Finn si Jake
 * pe tot parcursul jocului (toate nivelele).
 *
 * Resetat la inceput de joc nou. Actualizat din orice nivel.
 */

//  Implementat Tautul Danil
public class KillTracker {

    private static KillTracker instance;

    private int finnKills = 0;
    private int jakeKills = 0;

    // Kill-uri per nivel (pentru detalii in scoreboard)
    private int finnKillsL1_1 = 0, finnKillsL1_2 = 0, finnKillsL1_3 = 0;
    private int jakeKillsL1_1 = 0, jakeKillsL1_2 = 0, jakeKillsL1_3 = 0;
    // Level 2 — boss kills (Lich = contributii)
    private int finnKillsL2 = 0;
    private int jakeKillsL2 = 0;

    // Coins colectate
    private int finnCoins = 0;
    private int jakeCoins = 0;

    private KillTracker() {}

    public static KillTracker getInstance() {
        if (instance == null) instance = new KillTracker();
        return instance;
    }

    /** Reseteaza toate contoarele (la inceput de joc nou) */
    public static void reset() {
        instance = new KillTracker();
    }

    // ── Adaugare kills generice ──
    public void addFinnKill()  { finnKills++; }
    public void addJakeKill()  { jakeKills++; }

    // Adaugare kills per nivel
    public void addFinnKill(String level) {
        finnKills++;
        switch (level) {
            case "Level1_1" -> finnKillsL1_1++;
            case "Level1_2" -> finnKillsL1_2++;
            case "Level1_3" -> finnKillsL1_3++;
            case "Level2_1", "Level2_2" -> finnKillsL2++;
        }
    }

    public void addJakeKill(String level) {
        jakeKills++;
        switch (level) {
            case "Level1_1" -> jakeKillsL1_1++;
            case "Level1_2" -> jakeKillsL1_2++;
            case "Level1_3" -> jakeKillsL1_3++;
            case "Level2_1", "Level2_2" -> jakeKillsL2++;
        }
    }

    // Getteri ─
    public int getFinnKills()      { return finnKills; }
    public int getJakeKills()      { return jakeKills; }
    public int getTotalKills()     { return finnKills + jakeKills; }

    public int getFinnKillsL1_1()  { return finnKillsL1_1; }
    public int getFinnKillsL1_2()  { return finnKillsL1_2; }
    public int getFinnKillsL1_3()  { return finnKillsL1_3; }
    public int getFinnKillsL2()    { return finnKillsL2;   }

    public int getJakeKillsL1_1()  { return jakeKillsL1_1; }
    public int getJakeKillsL1_2()  { return jakeKillsL1_2; }
    public int getJakeKillsL1_3()  { return jakeKillsL1_3; }
    public int getJakeKillsL2()    { return jakeKillsL2;   }

    // Coins
    public void addFinnCoin()  { finnCoins++; }
    public void addJakeCoin()  { jakeCoins++; }
    public int  getFinnCoins() { return finnCoins; }
    public int  getJakeCoins() { return jakeCoins; }

    /** Cine a omorat mai multi inamici */
    public String getMVP() {
        if (finnKills > jakeKills) return "Finn";
        if (jakeKills > finnKills) return "Jake";
        return "Egalitate!";
    }
}