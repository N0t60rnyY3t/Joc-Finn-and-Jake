package player;

public abstract class PlayerFactory {
    public abstract Player createPlayer(float x, float y);
    public abstract Player createLevel2Player(float x, float y);
}