package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class CrackedWall extends GameElement {
    public CrackedWall(Point2D position) {
        super(position, "cracked-wall", 10);
    }
    @Override
    public void onExplosion(Room room) {
        // nada a fazer
    }
}
