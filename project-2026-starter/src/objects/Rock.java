package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Rock extends MovableElement {
    public Rock(Point2D position) {
        super(position, "rock", 12);
    }
    @Override
    protected void onPushed(GameElement pusher) {
        Room room = GameEngine.getInstance().getRoom();
        for (GameElement e : room.getElementsAt(getPosition())) {
            if (e instanceof Acid) {
                room.removeObject(this);
                return;
            }
        }
    }
}
