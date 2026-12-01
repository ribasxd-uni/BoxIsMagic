package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

import java.util.ArrayList;

public class Hole extends GameElement implements Interactable, Settleable {
    public Hole(Point2D position) {
        super(position, "hole", 7);
    }
    private boolean isCovered(Room room) {
        for (GameElement e : room.getElementsAt(getPosition())) {
            if (e instanceof Box) {
                return true;
            }
        }
        return false;
    }

   @Override
    public void interact(Room room) {
        for (GameElement e : room.getElementsAt(getPosition())) {
            if (isCovered(room)) {
                return;
            }
        }
        GameEngine.getInstance().restartLevel();
    }
    @Override
    public void settle(Room room) {
        if (isCovered(room)) {
            return;
        }
        for (GameElement e : new ArrayList<>(room.getElementsAt(getPosition()))) {
            if (e.fallsInHoles()) {
                room.removeObject(e);
            }
        }
    }
    @Override
    public void onExplosion(Room room) {
        // nada a fazer
    }
}   