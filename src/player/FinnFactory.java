package player;

import game.Finn;
import game.FinnL2;

public class FinnFactory extends player.PlayerFactory {
    @Override
    public player.Player createPlayer(float x, float y) { return new Finn(x, y); }
    @Override
    public player.Player createLevel2Player(float x, float y) { return new FinnL2(x, y); }
}