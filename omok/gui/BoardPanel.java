package omok.gui;

import omok.game.Board;
import omok.game.Player;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class BoardPanel extends JPanel{
    @FunctionalInterface
    public interface ClickListener{
        void placeClicked(int x, int y);
    }
    private final java.util.List<ClickListener> clickListeners = new java.util.ArrayList<>();
    private final Board board;
    private boolean boardLock;
    private Board.Place recentPlace;
    private java.util.List<Board.Place> winningRow;

    public BoardPanel(){
        this(new Board());
    }
    public BoardPanel(Board board){
        this.board = board;
        SquareBoardPanel panel = new SquareBoardPanel();
        setLayout(new GridBagLayout());
        add(panel);
    }
    public void addClickListener(ClickListener listener){
        clickListeners.add(listener);
    }
    public void reset(){
        winningRow = null;
    }
    public boolean isUnlocked(){
        return !boardLock;
    }
    public void lockBoard(){
        boardLock = true;
    }
    public void unlockBoard(){
        boardLock = false;
    }
    public void setRecentPlace(Board.Place place){
        recentPlace = place;
    }
    public void checkWinningRow(){
        if (winningRow == null)
            winningRow = (java.util.List<Board.Place>) board.winningRow();
    }
    private class SquareBoardPanel extends JPanel{
        private static final int MIN_TILE_SIZE = 10;
        private final int minSquareSize;
        private int mouseX,mouseY,tileSize,halfTileSize;
        private boolean mouseBound;
        private final Stroke outline = new BasicStroke(2f);
        public static final Color BOARD_COLOR = new Color(245,184,0,255);

        public SquareBoardPanel(){

            minSquareSize = (BoardPanel.this.board.size() + 1) * MIN_TILE_SIZE;
            setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
            Timer timer = new Timer(16/* approx 60pfs**/, (e -> repaint()));
            timer.start();
            // get x and y location
            MouseAdapter mouseAdapter = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    mouseBound = true;
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    mouseBound = false;
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    mouseX = e.getX();
                    mouseY = e.getY();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (BoardPanel.this.boardLock) return;
                    // get x and y location
                    int tmpX = ((mouseX - halfTileSize) / tileSize);
                    int tmpY = ((mouseY - halfTileSize) / tileSize);
                    tmpX = Math.min(tmpX, board.size() - 1);
                    tmpY = Math.min(tmpY, board.size() - 1);
                    int finalTmpY = tmpY;
                    int finalTmpX = tmpX;
                    BoardPanel.this.clickListeners.forEach(i -> i.placeClicked(finalTmpX, finalTmpY));
                    BoardPanel.this.checkWinningRow();
                }
            };
            addMouseListener(mouseAdapter);
            addMouseMotionListener(mouseAdapter);
        }
        /**
         * Refreshes the size of the tile depending on the panel size
         */
        protected void refreshSize(){
            int minSize = Math.min(getWidth(),getHeight());
            tileSize = minSize/(board.size()+1);
            halfTileSize = tileSize / 2;
        }
        /**
         * Draws a grid layout for the board
         * @param g the <code>Graphics</code> object to protect
         */
        protected void drawGrids(Graphics g){
            Graphics2D g2d = (Graphics2D) g;
            for(int i = 1; i <= board.size(); i++){
                int k = i * tileSize;
                // draw flat y-axis
                g2d.drawLine(k,0, k,getHeight());
                // draw flat x-axis
                g2d.drawLine(0,k,getWidth(),k);
            }
            Stroke tmp = g2d.getStroke();
            g2d.setStroke(outline);
            g2d.drawRect(0,0,getWidth(),getHeight());
            g2d.setStroke(tmp);
        }
        /**
         * Draws all pucks where the board is occupied
         * @param g the <code>Graphics</code> object to protect
         */
        protected final void drawCircles(Graphics g){
            for(int i = 0; i < board.size(); i++)
                for(int j = 0; j < board.size(); j++)
                    drawCircle(g,i,j);
        }
        /**
         * Draws a puck where a board is occupied
         * @param g the <code>Graphics</code> object to protect
         * @param i the int value for the row on the board
         * @param j the int value for the col on the board
         */
        protected void drawCircle(Graphics g, int i , int j){
            int offsetX = i * tileSize;
            int offsetY = j * tileSize;
            Graphics2D g2d = (Graphics2D) g;
            if(board.isOccupied(i,j)){
                Color currentPlayerColor = board.playerAt(i,j).getId()== Player.ID.BLACK?Color.BLACK:Color.WHITE;
                g2d.setColor(currentPlayerColor);
                g2d.fillOval(offsetX + halfTileSize,offsetY + halfTileSize, tileSize, tileSize);
                if(BoardPanel.this.winningRow == null &&
                        BoardPanel.this.recentPlace != null &&
                        recentPlace.x == i && recentPlace.y == j){
                    g2d.setColor(Color.RED);
                    g2d.fillOval(offsetX + halfTileSize,offsetY + halfTileSize, tileSize, tileSize);
                    Stroke stroke = g2d.getStroke();
                    g2d.setStroke(new BasicStroke(2f));
                    g2d.setColor(currentPlayerColor);
                    g2d.drawOval(offsetX + halfTileSize,offsetY + halfTileSize, tileSize, tileSize);
                    g2d.setStroke(stroke);
                    g2d.setColor(Color.BLACK);
                }
            }
        }
        protected void drawWinningRow(Graphics g){
            if(BoardPanel.this.winningRow == null) return;
            Graphics2D g2d = (Graphics2D) g;
            Stroke tmpStroke = g2d.getStroke();
            Color tmpColor = g2d.getColor();
            g2d.setStroke(new BasicStroke(2f));
            g2d.setColor(Color.RED);
            for(Board.Place place : winningRow){
                g2d.drawOval(place.x * tileSize + halfTileSize,place.y * tileSize + halfTileSize,tileSize,tileSize);
            }
            g2d.setStroke(tmpStroke);
            g2d.setColor(tmpColor);
        }
        public void paintComponent(Graphics g){
            super.paintComponent(g);
            refreshSize();
            g.setColor(BOARD_COLOR);
            g.fillRect(0,0,getWidth(),getHeight());
            g.setColor(Color.BLACK);
            drawGrids(g);
            drawCircles(g);
            drawWinningRow(g);
            int squareSize = tileSize * board.size() + halfTileSize;
            if(!boardLock &&
                    mouseBound &&
                    mouseX < squareSize &&
                    mouseY < squareSize){
                int tmpX = ((mouseX - halfTileSize)/tileSize) * tileSize;
                int tmpY = ((mouseY - halfTileSize)/tileSize) * tileSize;
                g.drawOval(tmpX + halfTileSize,tmpY + halfTileSize,tileSize,tileSize);
            }
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getPreferredSize() {
            int s = board.size() + 1;
            int height = (BoardPanel.this.getHeight() / s) * s;
            int width = (BoardPanel.this.getWidth() / s) * s;
            int min = Math.max(minSquareSize,Math.min(height,width));
            return new Dimension(min,min);
        }
    }
}
