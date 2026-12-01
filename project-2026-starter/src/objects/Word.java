package objects;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.Set;

public class Word extends MovableElement{

    public enum Kind { NOUN, VERB, PROPERTY }

    private static final Set<String> VERBS = Set.of("is");
    private static final Set<String> PROPERTIES = Set.of("win", "move", "stop");

    private final String text;

    public Word(Point2D position, String text) {
        super(position, "word-" + text, 15);
        this.text = text;
    }

    public String getText() {
        return text;
    }

    /** Devolve o tipo gramatical desta palavra. */
    public Kind getKind() {
        if (VERBS.contains(text)) {
            return Kind.VERB;
        }
        if (PROPERTIES.contains(text)) {
            return Kind.PROPERTY;
        }
        return Kind.NOUN;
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
