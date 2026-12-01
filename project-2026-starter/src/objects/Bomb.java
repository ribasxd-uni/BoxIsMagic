package objects;

import java.util.ArrayList;
import java.util.List;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Bomb extends MovableElement implements Tickable{
    private static final int FUSE_TICKS = 10;

    private boolean lit = false;
    private int ticks = 0;

    public Bomb(Point2D position) {
        super(position, "bomb", 15);
    }
    @Override
    protected void onPushed(GameElement pusher) {
        if (pusher instanceof Baba) {
            lit = true;
        }
    }

    @Override
    public void tick(Room room) {
        if (!lit) {
            return;
        }
        ticks++;
        if (ticks >= FUSE_TICKS) {
            explode(room);
        }
    }


    private void explode(Room room) {
        List<Point2D> area = new ArrayList<>(getPosition().getWideNeighbourhoodPoints());
        area.add(getPosition());
        List<GameElement> victims = new ArrayList<>();
        for (Point2D p : area) {
            if (room.isInside(p)) {
                victims.addAll(room.getElementsAt(p));
            }
        }
        for (GameElement e : victims) {
            e.onExplosion(room);
        }
    }

    
}
