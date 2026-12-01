package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public abstract class GameElement implements ImageTile {

    private Point2D position;
    private final String name;
    private final int layer;

    public GameElement(Point2D position, String name, int layer) {
        this.position = position;
        this.name = name;
        this.layer = layer;
    }

    @Override
    public Point2D getPosition() {
        return position;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getLayer() {
        return layer;
    }

    protected void setPosition(Point2D position) {
        this.position = position;
    }

    public boolean isTraversable() {
        return true; //por defeito tudo fica transv
    }
    public boolean canBeEnteredBy(GameElement mover, Direction d) {
        return isTraversable();
    }


    public boolean fallsInHoles() {
        return false;
    }


    public void onExplosion(Room room) {
        room.removeObject(this);
    }


}
    

