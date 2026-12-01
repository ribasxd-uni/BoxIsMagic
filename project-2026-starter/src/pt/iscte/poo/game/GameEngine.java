package pt.iscte.poo.game;

import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;

import objects.Baba;
import objects.Box;
import objects.Flag;
import objects.GameElement;
import objects.Tickable;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.observer.Observed;
import pt.iscte.poo.observer.Observer;
import pt.iscte.poo.utils.Direction;

public class GameEngine implements Observer {
    
    private static GameEngine INSTANCE = new GameEngine();
    private static final String ROOMS_DIRECTORY = "rooms";
    private int moves = 0;
    private int currentMoves = 0;
    private int level = 0;
    private Room currentRoom;
    private int lastTickProcessed = 0;
    private boolean gameOver = false;

    private GameEngine() {
        loadLevel(0);
    }

	public static GameEngine getInstance() {
		return INSTANCE;
	}

    @Override
    public void update(Observed source) {   
        if (gameOver) {
            return;
        }
        if (ImageGUI.getInstance().wasKeyPressed()) {

            int k = ImageGUI.getInstance().keyPressed();

            if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_UP || k == KeyEvent.VK_DOWN) {
                movePlayer(Direction.directionFor(k));
            }
            if (k == KeyEvent.VK_R) {
                restartLevel();
            }
            updateGUI();
        }

        int t = ImageGUI.getInstance().getTicks();
        while (lastTickProcessed < t) {
            processTick();
        }
        ImageGUI.getInstance().update();
}

    public void movePlayer(Direction d) {
        Room roomBefore = currentRoom;
        if (!getPlayer().move(d, currentRoom)) {
            return;
        }
        moves++;
        if (currentRoom != roomBefore) {
            return;
        }
        currentMoves++;
        currentRoom.updateRules();
        currentRoom.settle();
        if (currentRoom != roomBefore) {
            return;
        }
        if (playerReachedGoal()) {
            nextLevel();
            return;
        }
        currentRoom.notifyPlayerMoved(d);
        if (currentRoom != roomBefore) {
            return;
        }
        currentRoom.updateRules();
        currentRoom.settle();
        if (currentRoom == roomBefore) {
            updateStatus();
        }
    }
    private boolean playerReachedGoal(){
        for(GameElement e: currentRoom.getElementsAt(getPlayer().getPosition())){
            if (e instanceof Flag || (e instanceof Box && currentRoom.isBoxWin())){
                return true;
            }

        }
        return false;
    }

    private void processTick() {
        lastTickProcessed++;
        Room room = currentRoom;
        for (ImageTile t : new ArrayList<>(room.getObjects())) {
            if (room != currentRoom) return;   // o nivel reiniciou
            if (t instanceof Tickable && room.getObjects().contains(t))
                ((Tickable) t).tick(room);
        }
        updateGUI();
    }

    public void updateGUI() {
        if (currentRoom != null) {
            ImageGUI.getInstance().clearImages();
            ImageGUI.getInstance().addImages(currentRoom.getObjects());
        }
    }
 
    private void updateStatus() {
        String msg=("Nivel: " + currentRoom.getName() + " | Movimentos: " + currentMoves);
        if(playerReachedGoal()){
            msg+= "| Objetivo concluido";
            moves += currentMoves;
        }
        ImageGUI.getInstance().setStatusMessage(msg);
    }   

    private void loadLevel(int level) {
        try {
            currentRoom = Room.readRoom(new File(ROOMS_DIRECTORY + "/room" + level + ".txt"));
            this.level = level;
            currentRoom.updateRules();
            currentMoves = 0;
            updateGUI();
            updateStatus();
        } catch (FileNotFoundException e) {
        throw new IllegalStateException("Nivel nao encontrado: " + e.getMessage());}
    }

    private void nextLevel() {
        File next = new File(ROOMS_DIRECTORY + "/room" + (level + 1) + ".txt");
        if (next.exists()) {
            loadLevel(level + 1);
        } else {
            gameOver = true;
            ImageGUI.getInstance().setStatusMessage("Parabens! Concluiu todos os niveis com " + moves + " movimentos!");
        }
    }

    public Baba getPlayer() {
        return currentRoom.getPlayer();
    }

    public Room getRoom() {
        return currentRoom;
    }

    public void restartLevel() {
        loadLevel(level);
    }
}
