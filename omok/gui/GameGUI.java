package omok.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import omok.game.*;
public abstract class GameGUI extends JFrame{
    // global statics
    public static final int WIDTH = 300, HEIGHT = 420;
    public static String RESOURCE_PATH = "res/";

    // instance variables
//    public final LayoutManager layout = new BorderLayout();
    private JMenuBar menuBar;
    private JToolBar toolBar;
    protected BoardPanel boardPanel;
    protected Controller controller;
    private JPanel innerTopPanel, bottomPanel, parentCenterPanel;
    /**
     * Creates a new instance of GUIPlay using the default board.
     */
    public GameGUI(){
        this(new Board());
    }
    /**
     * Creates a new instance of GUIPlay using the provided board.
     * @param board the board to use for the omok.gui.game.
     */
    public GameGUI(Board board){
        /** init controller */
        controller = new Controller(board);
        boardPanel = new BoardPanel(controller.getBoard());

        /** init center panel */
        parentCenterPanel = new JPanel();
        parentCenterPanel.setPreferredSize(new Dimension(WIDTH,HEIGHT));
        parentCenterPanel.setLayout(new BoxLayout(parentCenterPanel,BoxLayout.Y_AXIS));

        /** init top panel */
        innerTopPanel = new JPanel();
        innerTopPanel.setPreferredSize(new Dimension(WIDTH,50));
        parentCenterPanel.add(innerTopPanel);

        /** init bottom panel */
        bottomPanel = new JPanel();
        bottomPanel.setPreferredSize(new Dimension(WIDTH,15));

        /** init menu and toolbar */
        menuBar = new JMenuBar();
        toolBar = new JToolBar();

        /** init frame info */
        setTitle("Omok");
        setPreferredSize(new Dimension(WIDTH,HEIGHT));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);
        setLocationRelativeTo(null);

        super.add(toolBar,BorderLayout.PAGE_START);
        super.add(parentCenterPanel,BorderLayout.CENTER);
        super.add(bottomPanel,BorderLayout.SOUTH);
        pack();
    }
    /**
     * Initializes the GUI elements and sets up the omok.gui.game.
     */
    protected void init(){
        setToolBar(toolBar);
        setMenu(menuBar);
        setTopPanel(innerTopPanel);
        setBoardPanel();
        setBottomPanel(bottomPanel);
        setupPlayAction();
        boardPanel.lockBoard();
    }
    /**
     Sets the menu bar for the Omok  window with options to start a new game or restart the current game.
     The "Play" option starts the game, and the "Restart" option restarts the game if it is currently in progress.
     */
    protected void setMenu(JMenuBar menu){
        setJMenuBar(menu);

    }
    /**
     * Sets up the action listeners for when a player places a stone on the board.
     */
    protected void setupPlayAction(){
        boardPanel.addClickListener(controller::placeStone);
        boardPanel.addClickListener((x,y) -> announceWinner());
    }
    /**
     * Sets up the toolbar.
     */
    protected abstract void setToolBar(JToolBar toolBar);

    /**
     * Creates a custom JButton with an image icon.
     * @param buttonText the text displayed on the button (can be null).
     * @param tooltip the text displayed when the mouse hovers over the button.
     * @param filepath the path to the image icon.
     * @return the new JButton.
     */
    protected JButton createCustomButton(String buttonText, String tooltip, String filepath){
        float square = 22;
        JButton button = new JButton(buttonText);
        Image image = new ImageIcon(filepath).getImage();
        button.setToolTipText(tooltip);
        button.setBorder(BorderFactory.createRaisedSoftBevelBorder());
        float scale = square / Math.max(image.getHeight(null),image.getWidth(null));
        image = scaleImage(image,scale);
        button.setIcon(new ImageIcon(image));
        return button;
    }
    /**
     * Starts the game and initializes the board panel.
     * @param e The ActionEvent associated with the start button.
     */
//    protected abstract void startGame(BoardPanel panel)
    protected void startGame(ActionEvent e){
        if(boardPanel.isUnlocked()){
            int out = JOptionPane.showConfirmDialog(this,"Confirm Restart");
            if(out != 0) return;
        }
        else {
            JOptionPane.showMessageDialog(this,"Game started");
        }
        controller.setDefaultHumanPlayers();

        controller.setStartingPlayer(controller.getPlayer());
        controller.startGame();
        boardPanel.unlockBoard();
        boardPanel.reset();
    }
    /**
     Announces the winner of the game by retrieving the winner from the controller,
     locking the board panel to prevent further moves, and displaying a message dialog
     with the name of the winner.
     If there is no winner (i.e. the game is still ongoing), the method simply returns.
     */
    protected void announceWinner(){
        Player player = controller.getWinner();
        if(player == null) return;
        boardPanel.lockBoard();
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,String.format("%s has won.",player.getId())));
    }
    /** Scale the given image. */
    public static Image scaleImage(Image image, float scale) {
        return image.getScaledInstance(
                (int) (image.getWidth(null) * scale),
                (int) (image.getHeight(null) * scale), 0);
    }

    /**
     This method sets up the center panel of the Omok omok.gui.game GUI. It creates a panel to hold the omok.gui.game board and
     the "Play" button, as well as a combo box for selecting the omok.gui.game mode. The omok.gui.game board is displayed using the
     BoardPanel class, and its size is determined based on the size of the board obtained from the omok.gui.game controller.
     */
    protected abstract void setTopPanel(JPanel panel);
    protected final void setBoardPanel(){
        int width = Math.max(WIDTH,Math.min(getWidth(),getHeight())) - 5;
        boardPanel.setPreferredSize(new Dimension(width,width));
        parentCenterPanel.add(boardPanel);
    }

    /**
     This method sets up the bottom panel of the Omok GUI. It creates a panel to hold the omok board and
     the "Play" button, as well as a combo box for selecting the omok mode. The omok.gui.game board is displayed using the
     BoardPanel class, and its size is determined based on the size of the board obtained from the omok controller.
     */
    protected abstract void setBottomPanel(JPanel panel);

    @Override
    public Component add(Component component){
        throw new RuntimeException("Cannot add new component!");
    }
    @Override
    public Component add(Component component, int pos){
        return this.add(component);
    }
    public void run(){
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
//    public static void main(String ... args){
//        GUIPlay ui = new GUIPlay();
//        ui.run();
//    }
}
