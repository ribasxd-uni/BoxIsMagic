package objects;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;
public class Flag extends MovableElement{


    public Flag(Point2D position) {
        super(position, "flag", 12);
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
