package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Box extends MovableElement {

    public Box(Point2D position) {
        super(position, "box", 15);
    }

    private boolean coversHole() {
        Room room = GameEngine.getInstance().getRoom();
        for (GameElement e : room.getElementsAt(getPosition())) {
            if (e instanceof Hole) {
                return true;
            }
        }
        return false;
    }
    @Override
    public boolean isTraversable() {
        if (coversHole()) {
            return true;
        }
        return !GameEngine.getInstance().getRoom().isBoxMove()
                && !GameEngine.getInstance().getRoom().isBoxStop();
    }

    @Override
    public boolean canBePushed(Direction d, GameElement pusher) {
        return !coversHole() && GameEngine.getInstance().getRoom().isBoxMove() && super.canBePushed(d, pusher);
    }

    @Override
    public boolean fallsInHoles() {
        return false;
    }
}




