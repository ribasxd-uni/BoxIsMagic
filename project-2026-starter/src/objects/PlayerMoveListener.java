package objects;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;

public interface PlayerMoveListener {
    void onPlayerMove(Direction d, Room room);
}
