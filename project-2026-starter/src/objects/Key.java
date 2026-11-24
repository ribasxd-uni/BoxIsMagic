package objects;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Key extends MovableElement{

    public Key(Point2D position) {
        super(position, "key", 12);
    }

    @Override
    public boolean isTraversable() {
        return true;
    }

    @Override
    public boolean canBePushed(Direction d, GameElement pusher){
        if(pusher instanceof Baba){
            return false;
        }
        return super.canBePushed(d, pusher);
    }
}


//a espera q eu implemente a mudança de nivel, para eu poder personalizar a dica dada perante o nivel