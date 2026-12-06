package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.ArrayList;


public class Acid extends MovableElement {

    public Acid(Point2D position) {
        super(position, "acid", 13);
    }

    @Override
    protected boolean canShareCellWith(GameElement e, Direction d) {
        if (e instanceof Rock) {
            return true;
        }
        return super.canShareCellWith(e, d);
    }

    @Override
    public boolean canBeEnteredBy(GameElement mover, Direction d) {
        return mover instanceof Rock;
    }

    @Override
    public void push(Direction d, GameElement pusher) {
        Room room = GameEngine.getInstance().getRoom();
        Point2D next = getPosition().plus(d.asVector());
        for (GameElement e : new ArrayList<>(room.getElementsAt(next))) {
            if (e instanceof Rock) {
                room.removeObject(e);
            }
        }
        super.push(d, pusher);
    }

    @Override
    protected void onPushed(GameElement pusher) {
        if (pusher instanceof Baba) {
            GameEngine.getInstance().restartLevel();
        }
    }
}