package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Word extends MovableElement{

    private final String text;

    public Word(Point2D position, String text) {
        super(position, "word-" + text, 15);
        this.text = text;
    }

    public String getText() {
        return text;
    }

    @Override
    public boolean canBePushed(Direction d, GameElement pusher) {
        Point2D next = getPosition().plus(d.asVector());
        for (GameElement e : GameEngine.getInstance().getRoom().getElementsAt(next)) {
            if (e instanceof Word) {
                return false;
            }
        }
        return super.canBePushed(d, pusher);
    }
}
