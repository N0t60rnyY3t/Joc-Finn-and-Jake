package main;

import game.GameWindow;
import player.Player;

public class Links {
    private Game game;
    private GameWindow gameWindow;
    private map.Level1_1 level1_1;

    private Player finn;
    private Player jake;

    public Links() {}

    public GameWindow gameWindow() { return gameWindow; }
    public void setGameWindow(GameWindow gameWindow) { this.gameWindow = gameWindow; }

    public map.Level1_1 level1_1() { return level1_1; }
    public void setLevel1_1(map.Level1_1 level1_1) { this.level1_1 = level1_1; }

    public Player getFinn() { return finn; }
    public void setFinn(Player finn) { this.finn = finn; }

    public Player getJake() { return jake; }
    public void setJake(Player jake) { this.jake = jake; }
}