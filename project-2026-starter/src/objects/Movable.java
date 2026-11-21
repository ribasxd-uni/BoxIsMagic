package objects;

import pt.iscte.poo.utils.Direction;

public interface Movable {

    boolean canBePushed(Direction d, GameElement pusher);

    void push(Direction d, GameElement pusher);

}
