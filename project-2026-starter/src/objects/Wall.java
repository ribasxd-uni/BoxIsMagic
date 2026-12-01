package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;


public class Wall extends GameElement {

    public Wall(Point2D position) {
        super(position, "wall", 10);
    }

    @Override
    public boolean isTraversable() {
        return false;
    }
    @Override
    public void onExplosion(Room room) {
        room.removeObject(this);
        room.addObject(new CrackedWall(getPosition()));
    }
    
}
