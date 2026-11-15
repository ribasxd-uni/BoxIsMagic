package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

/** Personagem controlada pelo jogador. */
public class Baba extends GameElement {

    private String direction = "r";

    public Baba(Point2D position) {
        super(position, "baba", 25);
    }

    @Override
    public String getName() {
        return "baba-" + direction;
    }

    public boolean move(Direction d, Room room) {
        switch (d) {
            case UP:    direction = "u"; break;
            case DOWN:  direction = "d"; break;
            case LEFT:  direction = "l"; break;
            case RIGHT: direction = "r"; break;
        }
        Point2D next = getPosition().plus(d.asVector());
        if (room.canEnter(next)) {
            setPosition(next);
            return true;
        }
        return false;
    }
}