package player;

import game.Jake;
import game.JakeL2;

public class JakeFactory extends player.PlayerFactory {
    @Override
    public player.Player createPlayer(float x, float y) { return new Jake(x, y); }
    @Override
    public player.Player createLevel2Player(float x, float y) { return new JakeL2(x, y); }
}