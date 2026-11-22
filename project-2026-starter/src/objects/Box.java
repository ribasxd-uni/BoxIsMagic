package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Box extends MovableElement {

    public Box(Point2D position) {
        super(position, "box", 15);
    }
    @Override
    public boolean isTraversable() {
        return !GameEngine.getInstance().getRoom().isBoxMove()
                && !GameEngine.getInstance().getRoom().isBoxStop();
    }
    @Override
    public boolean canBePushed(Direction d, GameElement pusher) {
        return GameEngine.getInstance().getRoom().isBoxMove() && super.canBePushed(d, pusher);
    }
}




