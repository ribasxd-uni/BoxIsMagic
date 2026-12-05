package pt.iscte.poo.game;

import java.util.HashSet;
import java.util.Set;

import objects.GameElement;
import objects.Word;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;


public class RuleSet {

    // regras ativas, no formato "sujeito verbo complemento"
    private final Set<String> rules = new HashSet<>();


    public boolean has(String subject, String verb, String complement) {
        return rules.contains(subject + " " + verb + " " + complement);
    }

    public void update(Room room) {
        rules.clear();
        for (GameElement e : room.getElements(x -> x instanceof Word)) {
            Word w = (Word) e;
            if (w.getKind() == Word.Kind.VERB) {
                checkSentence(room, w.getPosition(), Direction.RIGHT);
                checkSentence(room, w.getPosition(), Direction.DOWN);
            }
        }
    }


    private void checkSentence(Room room, Point2D verbPos, Direction d) {
        Word verb = wordAt(room, verbPos);
        Word before = wordAt(room, verbPos.plus(d.opposite().asVector()));
        Word after = wordAt(room, verbPos.plus(d.asVector()));
        if (verb == null || before == null || after == null) {
            return;
        }
        if (before.getKind() != Word.Kind.NOUN || after.getKind() == Word.Kind.VERB) {
            return;
        }
        rules.add(before.getText() + " " + verb.getText() + " " + after.getText());
    }


    private Word wordAt(Room room, Point2D p) {
        for (GameElement e : room.getElementsAt(p)) {
            if (e instanceof Word) {
                return (Word) e;
            }
        }
        return null;
    }
}