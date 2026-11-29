package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Statue extends GameElement implements Interactable, Tickable {
    
    private int ticks = 0;

    public Statue(Point2D position) {
        super(position, "statue", 20);
    }

    @Override
    public void interact(Room room) {
        GameEngine.getInstance().restartLevel();
    }

    @Override
    public void tick(Room room) {

        if (room.isStatueStop()) {
            return;                       
        }

        ticks = ticks + 1;
        if (ticks < 2) {
            return;                       
        }
        ticks = 0;

        Direction d = Direction.random();
        Point2D next = getPosition().plus(d.asVector());

        if (canMoveTo(next, room)) {
            setPosition(next);
            if (next.equals(room.getPlayer().getPosition())) {
                interact(room);          
            }
        }
    }

    private boolean canMoveTo(Point2D p, Room room) {
        if (!room.isInside(p)) {
            return false;
        }
        for (GameElement e : room.getElementsAt(p)) {
            if (!e.isTraversable()) {
                return false;
            }
        }
        return true;
    }
}
