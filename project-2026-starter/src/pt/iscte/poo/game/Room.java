package pt.iscte.poo.game;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import objects.*;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Room {

    private List<ImageTile> objects;
    private String roomName;
    private Baba player;
    private int cols;
    private int rows;

    public Room() {
        objects = new ArrayList<>();
    }

    private void setName(String name) {
        roomName = name;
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

    public boolean isInside(Point2D p) {
        return p.getX() >= 0 && p.getX() < cols && p.getY() >= 0 && p.getY() < rows;
    }

    public boolean hasRule(String subject, String verb, String complement) {
        return rules.contains(subject + " " + verb + " " + complement);
    }

    public boolean isBoxWin() { return hasRule("box", "is", "win"); }

    public boolean isBoxMove() { return hasRule("box", "is", "move"); }

    public boolean isBoxStop() { return hasRule("box", "is", "stop"); }

    public boolean isStatueStop() { return hasRule("statue", "is", "stop"); }

    private final Set<String> rules = new HashSet<>();

    public void updateRules(){
        rules.clear();
        for (ImageTile t : objects) {
            if (t instanceof Word && ((Word) t).getKind() == Word.Kind.VERB) {
                checkSentence(t.getPosition(), Direction.RIGHT);
                checkSentence(t.getPosition(), Direction.DOWN);
            }
        }
        player.setLizard(hasRule("baba", "is", "lizard"));

    }
    private void checkSentence(Point2D verbPos, Direction d){
        Word verb = wordAt(verbPos);
        Word before = wordAt(verbPos.plus(d.opposite().asVector()));
        Word after = wordAt(verbPos.plus(d.asVector()));
        if (verb == null || before == null || after == null) {
            return;
        }
        if (before.getKind() != Word.Kind.NOUN || after.getKind() == Word.Kind.VERB) {
            return;
        }
        rules.add(before.getText() + " " + verb.getText() + " " + after.getText());

    }


    private Word wordAt(Point2D p) {
        for (GameElement e : getElementsAt(p)) {
            if (e instanceof Word) {
                return (Word) e;
            }
        }
        return null;
    }

    /**
     * Lê um ficheiro de nivel e cria uma Room correspondente
     * @param f ficheiro do nivel
     * @throws FileNotFoundException se o ficheiro nao existir
     */
    public static Room readRoom(File f) throws FileNotFoundException {
        Room r = new Room();
        r.setName(f.getName());

        try (Scanner sc = new Scanner(f)) {

            String[] dims = sc.nextLine().split(",");
            r.cols = Integer.parseInt(dims[0].trim());
            r.rows = Integer.parseInt(dims[1].trim());


            for (int y = 0; y < r.rows; y++)
                for (int x = 0; x < r.cols; x++)
                    r.addObject(new Dirt(new Point2D(x, y)));


            for (int y = 0; y < r.rows; y++) {
                String line = sc.nextLine();
                for (int x = 0; x < r.cols; x++) {
                    char c = x < line.length() ? line.charAt(x) : ' ';
                    r.addMapElement(c, new Point2D(x, y));
                }
            }


            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty())
                    continue;
                String[] p = line.split(",");
                Point2D pos = new Point2D(Integer.parseInt(p[1].trim()), Integer.parseInt(p[2].trim()));
                String dir = p.length > 3 ? p[3].trim() : null;
                r.addNamedObject(p[0].trim(), pos, dir);
            }
        }
        return r;
    }


    private void addMapElement(char c, Point2D pos) {
        switch (c) {
            case 'X':
                addObject(new Wall(pos));
                break;
            case 'x':
                addObject(new CrackedWall(pos));
                break;
            case 'H':
                addObject(new Hole(pos));
                break;
            case 'g':
                addObject(new Grass(pos));
                break;

            default:
                break;
        }
    }


    private void addNamedObject(String name, Point2D pos, String dir) {
        switch (name) {
            case "baba":
                player = new Baba(pos);
                addObject(player);
                break;
            case "box":
                addObject(new Box(pos));
                break;
            case "bomb":
                addObject(new Bomb(pos));
                break;
            case "rock":
                addObject(new Rock(pos));
                break;
            case "flag":
                addObject(new Flag(pos));
                break;
            case "key":
                addObject(new Key(pos, HINTS.get(roomName)));
                break;
            case "statue":
                addObject(new Statue(pos));
                break;
            case "acid":
                addObject(new Acid(pos));
                break;
            case "ghost":
                addObject(new Ghost(pos, Ghost.directionFromLetter(dir)));
                break;
            default:
                if (name.startsWith("word") && name.length() > 4) {
                    addObject(new Word(pos, name.substring(4).toLowerCase()));
                }
                break;
        }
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

    
    /** Devolve os elementos da sala que satisfazem o filtro. */
    public List<GameElement> getElements(Predicate<GameElement> filter) {
        return objects.stream()
                .filter(t -> t instanceof GameElement)
                .map(t -> (GameElement) t)
                .filter(filter)
                .collect(Collectors.toList());
    }

    public List<GameElement> getElementsAt(Point2D p) {
        return getElements(e -> e.getPosition().equals(p));
    }

    /** Existe algum elemento na posicao p que satisfaz o filtro? */
    public boolean hasElementAt(Point2D p, Predicate<GameElement> filter) {
        return getElementsAt(p).stream().anyMatch(filter);
    }

    private static final Map<String, String> HINTS = Map.of(
        "room0.txt", "O baba cai no buraco, talvez se fosse tapado seria mais fácil",
        "room1.txt", "Que caixa pesada!  Algo deve estar a impedir que a caixa se mova.",
        "room2.txt", "A bandeira despareceu! Tem que haver outro caminho",
        "room3.txt", "Boooo, que fantasma assustador! Aquele frasco de àcido também parece perigoso.",
        "room4.txt", "A flag está coberta por uma parede, talvez se fosse possivel escalar a parede seria mais fácil",
        "room5.txt", "Que guarda amedrontador! Há de haver uma maneira de o parar"
    );
}