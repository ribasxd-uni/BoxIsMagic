package objects;

import java.util.List;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Baba extends GameElement {

    private String direction = "r";
    private boolean lizard = false;

    public Baba(Point2D position) {
        super(position, "baba", 25);
    }

    @Override
    public String getName() {                           
        return (lizard ? "lizard-" : "baba-") + direction;
    }

    public boolean move(Direction d, Room room) {
        switch (d) {
            case UP:    direction = "u"; break;
            case DOWN:  direction = "d"; break;
            case LEFT:  direction = "l"; break;
            case RIGHT: direction = "r"; break;
        }

        Point2D next = getPosition().plus(d.asVector());

        if (!room.isInside(next)) {
            return false;
        }
    
        List<GameElement> inFront = room.getElementsAt(next);

        for (GameElement e : inFront) {
            if (!canEnter(e, d)) {
                return false;
            }
        }
    
        for (GameElement e : inFront) {
            if (e instanceof Movable && ((Movable) e).canBePushed(d, this)) {
                ((Movable) e).push(d, this);
            }
        }
    
        setPosition(next);
        for (GameElement e : room.getElementsAt(next)) {
            if (e instanceof Interactable) {
                ((Interactable) e).interact(room);
            }
        }
        
        return true;
    }

    private boolean canEnter(GameElement e, Direction d) {
        if (e instanceof Movable && ((Movable) e).canBePushed(d, this)) {
            return true;
        }
        if (lizard && e instanceof Wall) {               
            return true;
        }
        return e.isTraversable();
    }
    public void setLizard(boolean lizard) {
        this.lizard = lizard;
    }
    
    @Override
    public void onExplosion(Room room) {
        GameEngine.getInstance().restartLevel();
    }
}