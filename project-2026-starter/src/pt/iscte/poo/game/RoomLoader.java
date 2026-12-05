package pt.iscte.poo.game;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Map;
import java.util.Scanner;

import objects.*;
import pt.iscte.poo.utils.Point2D;

/**
 * Le um ficheiro de nivel e constroi a Room correspondente. E a unica classe
 * que conhece o formato dos ficheiros e as dicas de cada nivel.
 */
public class RoomLoader {

    private static final Map<String, String> HINTS = Map.of(
            "room0.txt", "O baba cai no buraco, talvez se fosse tapado seria mais fácil",
            "room1.txt", "Que caixa pesada!  Algo deve estar a impedir que a caixa se mova.",
            "room2.txt", "A bandeira despareceu! Tem que haver outro caminho",
            "room3.txt", "Boooo, que fantasma assustador! Aquele frasco de àcido também parece perigoso.",
            "room4.txt", "A flag está coberta por uma parede, talvez se fosse possivel escalar a parede seria mais fácil",
            "room5.txt", "Que guarda amedrontador! Há de haver uma maneira de o parar"
    );

    private RoomLoader() {
        // so metodos estaticos
    }

    /**
     * Le um ficheiro de nivel e cria uma Room correspondente
     * @param f ficheiro do nivel
     * @throws FileNotFoundException se o ficheiro nao existir
     */
    public static Room readRoom(File f) throws FileNotFoundException {
        Room r;
        try (Scanner sc = new Scanner(f)) {

            String[] dims = sc.nextLine().split(",");
            int cols = Integer.parseInt(dims[0].trim());
            int rows = Integer.parseInt(dims[1].trim());
            r = new Room(f.getName(), cols, rows);

            for (int y = 0; y < rows; y++)
                for (int x = 0; x < cols; x++)
                    r.addObject(new Dirt(new Point2D(x, y)));

            for (int y = 0; y < rows; y++) {
                String line = sc.nextLine();
                for (int x = 0; x < cols; x++) {
                    char c = x < line.length() ? line.charAt(x) : ' ';
                    addMapElement(r, c, new Point2D(x, y));
                }
            }

            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty())
                    continue;
                String[] p = line.split(",");
                Point2D pos = new Point2D(Integer.parseInt(p[1].trim()), Integer.parseInt(p[2].trim()));
                String dir = p.length > 3 ? p[3].trim() : null;
                addNamedObject(r, p[0].trim(), pos, dir);
            }
        }
        return r;
    }

    /** Cria o elemento representado por um caractere do mapa e junta-o a sala. */
    private static void addMapElement(Room r, char c, Point2D pos) {
        switch (c) {
            case 'X':
                r.addObject(new Wall(pos));
                break;
            case 'x':
                r.addObject(new CrackedWall(pos));
                break;
            case 'H':
                r.addObject(new Hole(pos));
                break;
            case 'g':
                r.addObject(new Grass(pos));
                break;
            default:
                break;
        }
    }

    /** Cria o objeto indicado pelo nome (linha "nome,x,y[,direcao]") e junta-o a sala. */
    private static void addNamedObject(Room r, String name, Point2D pos, String dir) {
        switch (name) {
            case "baba":
                r.setPlayer(new Baba(pos));
                break;
            case "box":
                r.addObject(new Box(pos));
                break;
            case "bomb":
                r.addObject(new Bomb(pos));
                break;
            case "rock":
                r.addObject(new Rock(pos));
                break;
            case "flag":
                r.addObject(new Flag(pos));
                break;
            case "key":
                r.addObject(new Key(pos, HINTS.get(r.getName())));
                break;
            case "statue":
                r.addObject(new Statue(pos));
                break;
            case "acid":
                r.addObject(new Acid(pos));
                break;
            case "ghost":
                r.addObject(new Ghost(pos, Ghost.directionFromLetter(dir)));
                break;
            default:

                if (name.startsWith("word") && name.length() > 4) {
                    r.addObject(new Word(pos, name.substring(4).toLowerCase()));
                }
                break;
        }
    }
}
