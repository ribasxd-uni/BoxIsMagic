package pt.iscte.poo.game;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;  //select do professor
import java.util.stream.Collectors;  //select do professor

import objects.Baba;
import objects.GameElement;
import objects.PlayerMoveListener;
import objects.Settleable;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Room {

    private List<ImageTile> objects;
    private String roomName;
    private Baba player;
    private final int cols;
    private final int rows;
    private final RuleSet ruleSet = new RuleSet();

    public Room(String name, int cols, int rows) {
        this.roomName = name;
        this.cols = cols;
        this.rows = rows;
        objects = new ArrayList<>();
    }

    public String getName() {
        return roomName;
    }

    public void addObject(ImageTile obj) {
        objects.add(obj);
    }

    public List<ImageTile> getObjects() {
        return objects;
    }

    public Baba getPlayer() {
        return player;
    }

    public void setPlayer(Baba player) {
        this.player = player;
        addObject(player);
    }

    public boolean isInside(Point2D p) {
        return p.getX() >= 0 && p.getX() < cols && p.getY() >= 0 && p.getY() < rows;
    }

    public boolean hasRule(String subject, String verb, String complement) {
        return ruleSet.has(subject, verb, complement);
    }

    public boolean isBoxWin() { return hasRule("box", "is", "win"); }

    public boolean isBoxMove() { return hasRule("box", "is", "move"); }

    public boolean isBoxStop() { return hasRule("box", "is", "stop"); }

    public boolean isStatueStop() { return hasRule("statue", "is", "stop"); }

    public void updateRules(){
        ruleSet.update(this);
        player.setLizard(hasRule("baba", "is", "lizard"));

    }

    public boolean hasConflictingRules() {
        return (isBoxStop() && isBoxMove()) || (isBoxMove() && isBoxWin());
    }

    public void removeObject(ImageTile obj) {
        objects.remove(obj);
    }

    public void settle() {
        for (ImageTile t : new ArrayList<>(objects)) {
            if (t instanceof Settleable && objects.contains(t)) {
                ((Settleable) t).settle(this);
                if (GameEngine.getInstance().getRoom() != this) {
                    return;
                }
            }
        }
    }

    public void notifyPlayerMoved(Direction d) {
        for (ImageTile t : new ArrayList<>(objects)) {
            if (t instanceof PlayerMoveListener && objects.contains(t)) {
                ((PlayerMoveListener) t).onPlayerMove(d, this);
                if (GameEngine.getInstance().getRoom() != this) {
                    return;
                }
            }
        }
    }

    public List<GameElement> getElements(Predicate<GameElement> filter) {
        return objects.stream()
                .filter(t -> t instanceof GameElement)
                .map(t -> (GameElement) t)
                .filter(filter)
                .collect(Collectors.toList());
    }

    public List<GameElement> getElementsAt(Point2D p) {
        return getElements(e -> e.getPosition().equals(p));

//    List<GameElement> result = new ArrayList<>();
//        for (ImageTile t : objects) {
//          if (t instanceof GameElement && t.getPosition().equals(p)) {
//              result.add((GameElement) t);
//          }
//        }
//    }
//    return result;
    }

    public boolean hasElementAt(Point2D p, Predicate<GameElement> filter) {
        return getElementsAt(p).stream().anyMatch(filter);
    }
}