package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Hole extends GameElement implements Interactable {
    public Hole(Point2D position) {
        super(position, "hole", 7);
    }

   @Override
    public void interact(Room room) {
        for (GameElement e : room.getElementsAt(getPosition())) {
            if (e instanceof Box) {
                return;
            }
        }
        GameEngine.getInstance().restartLevel();
    }
}   