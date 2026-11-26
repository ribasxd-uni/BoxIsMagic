package objects;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.utils.Point2D;

public class Key extends GameElement implements Interactable {

    private final String hint;

    public Key(Point2D position, String hint) {
        super(position, "key", 12);
        this.hint = hint;
    }

    @Override
    public void interact(Room room) {
        ImageGUI.getInstance().showMessage("Dica", hint);
        room.removeObject(this);
    }

    
}


//a espera q eu implemente a mudança de nivel, para eu poder personalizar a dica dada perante o nivel