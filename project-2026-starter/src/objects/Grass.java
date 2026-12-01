package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Grass extends GameElement {
    public Grass(Point2D position) {
        super(position, "grass", 6);
    }

    @Override
    public void onExplosion(Room room) {
        // nada a fazer
    }
}