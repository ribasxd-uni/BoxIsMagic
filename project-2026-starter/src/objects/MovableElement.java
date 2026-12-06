package objects;

import java.util.ArrayList;
import java.util.List;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public abstract class MovableElement extends GameElement implements Movable {


    public MovableElement(Point2D position, String name, int layer) {
        super(position, name, layer);
    }

    @Override
    public boolean isTraversable() {
        return false;
    }

   @Override
    public boolean canBePushed(Direction d, GameElement pusher) {
        Room room = GameEngine.getInstance().getRoom();
        Point2D newPosition = getPosition().plus(d.asVector());

        if (!room.isInside(newPosition)) {
            return false;
        }

        for (GameElement e : room.getElementsAt(newPosition)) {
            if (!canShareCellWith(e, d)) {
                return false; 
            }
        }
        return true;
    }

    protected boolean canShareCellWith(GameElement e, Direction d) {
        if (e instanceof Movable && ((Movable) e).canBePushed(d, this)) {
            return true;
        }
        return e.canBeEnteredBy(this, d);
    }
    @Override
    public boolean fallsInHoles() {
        return true;
    }


    @Override
    public void push(Direction d, GameElement pusher) {
        Room room = GameEngine.getInstance().getRoom();
        Point2D newPosition = getPosition().plus(d.asVector());

        List<GameElement> inFront = new ArrayList<>(room.getElementsAt(newPosition));

        for (GameElement e : inFront) {
            if (e instanceof Movable && ((Movable) e).canBePushed(d, this)) {
                ((Movable) e).push(d, this);
            }
        }
        setPosition(newPosition);
        onPushed(pusher);
    }
    
    protected void onPushed(GameElement pusher) {
        // Default implementation does nothing
    }
}
