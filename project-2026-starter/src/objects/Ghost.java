package objects;

import java.util.List;

import pt.iscte.poo.game.GameEngine;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;


public class Ghost extends GameElement implements Interactable, Settleable, PlayerMoveListener {

        private Direction facing;

        public Ghost(Point2D position, Direction facing) {
            super(position, "ghost", 22);
            this.facing = facing;
        }

        /**
         * O nome da imagem depende da direcao em que o fantasma esta virado.
         */
        @Override
        public String getName() {
            switch (facing) {
                case UP:
                    return "ghost-u";
                case DOWN:
                    return "ghost-d";
                case LEFT:
                    return "ghost-l";
                default:
                    return "ghost-r";
            }
        }

        /**
         * Converte a letra do ficheiro de nivel (u, d, l, r) numa direcao.
         */
        public static Direction directionFromLetter(String s) {
            if (s != null) {
                switch (s.trim().toLowerCase()) {
                    case "u":
                        return Direction.UP;
                    case "d":
                        return Direction.DOWN;
                    case "l":
                        return Direction.LEFT;
                    default:
                        break;
                }
            }
            return Direction.RIGHT;
        }

        /**
         * O fantasma e transponivel: quem entra nele (o jogador) interage com ele.
         */
        @Override
        public boolean isTraversable() {
            return true;
        }

        @Override
        public boolean fallsInHoles() {
            return true;
        }

        /**
         * O jogador morre ao interagir com o fantasma.
         */
        @Override
        public void interact(Room room) {
            GameEngine.getInstance().restartLevel();
        }

        /**
         * Move-se uma celula na direcao oposta a do jogador.
         */
        @Override
        public void onPlayerMove(Direction d, Room room) {
            facing = d.opposite();
            Point2D next = getPosition().plus(facing.asVector());
            if (!room.isInside(next)) {
                return;
            }
            List<GameElement> inFront = room.getElementsAt(next);
            for (GameElement e : inFront) {
                if (!canEnter(e, facing)) {
                    return;
                }
            }
            for (GameElement e : inFront) {
                if (e instanceof Movable && ((Movable) e).canBePushed(facing, this)) {
                    ((Movable) e).push(facing, this);
                }
            }
            setPosition(next);
        }

        /**
         * O fantasma passa por paredes, empurra o que for empurravel e respeita o resto.
         */
        private boolean canEnter(GameElement e, Direction d) {
            if (e instanceof Movable && ((Movable) e).canBePushed(d, this)) {
                return true;
            }
            if (e instanceof Wall) {
                return true;
            }
            return e.canBeEnteredBy(this, d);
        }

        /**
         * O jogador morre se estiver na celula do fantasma ou se este estiver na bandeira.
         */
        @Override
        public void settle(Room room) {
            for (GameElement e : room.getElementsAt(getPosition())) {
                if (e instanceof Baba || e instanceof Flag) {
                    GameEngine.getInstance().restartLevel();
                    return;
                }
            }
        }
}
