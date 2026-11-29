package pt.iscte.poo.game;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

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
    private boolean boxWin;
    private boolean boxMove;
    private boolean boxStop;
    private boolean statueStop;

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

    public boolean isBoxWin() {
        return boxWin;
    }

    public boolean isBoxMove() {
        return boxMove;
    }

    public boolean isBoxStop() {
        return boxStop;
    }

    public boolean isStatueStop() { return statueStop; }

    public void updateRules(){
        boxWin= false;
        boxMove= false;
        boxStop= false;
        player.setLizard(false);
        for (ImageTile t : objects) {
            if (t instanceof Word && ((Word) t).getText().equals("is")) {
                checkSentence(t.getPosition(), Direction.RIGHT);
                checkSentence(t.getPosition(), Direction.DOWN);
            }
        }

    }
    private void checkSentence(Point2D is, Direction d){
        Word before= wordAt(is.plus(d.opposite().asVector()));
        Word after= wordAt(is.plus(d.asVector()));
        if (before == null || after == null) {
            return;
        }
        if (before.getText().equals("baba")) {
            if (after.getText().equals("lizard")) {
                player.setLizard(true);
            }
            return;
        }
        if (before.getText().equals("statue")) {
            if (after.getText().equals("stop")) statueStop = true;
            return;
        }
        if (!before.getText().equals("box")) {
            return;
        }
        switch (after.getText()){
            case "win":  boxWin = true;  break;
            case "move": boxMove = true; break;
            case "stop": boxStop = true; break;
            default: break;
        }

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
                r.addNamedObject(p[0].trim(), pos);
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


    private void addNamedObject(String name, Point2D pos) {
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
            case "wordBox":
                addObject(new Word(pos, "box"));
                break;
            case "wordIs":
                addObject(new Word(pos, "is"));
                break;
            case "wordWin":
                addObject(new Word(pos, "win"));
                break;
            case "wordMove":
                addObject(new Word(pos, "move"));
                break;
            case "wordStop":
                addObject(new Word(pos, "stop"));
                break;
            case "key":
                addObject(new Key(pos, HINTS.get(roomName)));
                break;
            case "wordBaba":
                addObject(new Word(pos, "baba"));
                break;
            case "wordLizard":
                addObject(new Word(pos, "lizard"));
                break; 
            case "statue":
                addObject(new Statue(pos));
                break;
            case "wordStatue":
                addObject(new Word(pos, "statue"));
                break;
            default:
                break;
        }
    }

    public void removeObject(ImageTile obj) {
        objects.remove(obj);
    }
    
    public List<GameElement> getElementsAt(Point2D p) {
        List<GameElement> result = new ArrayList<>();
        for (ImageTile t : objects) {
            if (t instanceof GameElement && t.getPosition().equals(p)) {
                result.add((GameElement) t);
            }
        }
        return result;
    }

    private static final Map<String, String> HINTS = Map.of(
        "room0.txt", "O baba cai no buraco, talvez se fosse tapado seria mais fácil",
        "room1.txt", "Que caixa pesada!  Seria tão bom passar por cima dela",
        "room2.txt", "A bandeira despareceu! Tem que haver outro caminho",
        "room3.txt", "A flag está coberta por uma parede, talvez se fosse possivel escalar a parede seria mais fácil",
        "room4.txt", "Que guarda amedrontador! Há de haver uma maneira de o parar"
    );
}