package omok.gui;

import omok.game.Controller;
import omok.game.HumanPlayer;
import omok.game.Player;
import omok.net.NetworkAdapter;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import omok.util.Requests;
import org.json.*; /** https://mvnrepository.com/artifact/org.json/json */
public class GameGUIFactory {
    public enum Type{
        LOCAL_GUI,
        ONLINE_SOCKET_GUI,
        ONLINE_HTTP_GUI;
    }
    private GameGUIFactory(){}
    public static GameGUI createGUI(Type type){
        switch (type){
            case LOCAL_GUI -> {
                return new LocalGameGUI();
            }
            case ONLINE_HTTP_GUI -> {
                return new OnlineHttpGameGUI();
            }
            case ONLINE_SOCKET_GUI -> {
                return new OnlineSocketGameGUI();
            }
            default -> { return null;}
        }
    }
    public static GameGUI createLocalGUI(){
        return new LocalGameGUI();
    }
    public static GameGUI createOnlineHttpGUI(){
        return new OnlineHttpGameGUI();
    }
    public static GameGUI createOnlineSocketGUI(int port){
        return new OnlineSocketGameGUI(port);
    }
    public static GameGUI createOnlineSocketGUI(){
        return new OnlineSocketGameGUI();
    }
    private static class LocalGameGUI extends GameGUI {
        Controller.GameMode mode;
        JLabel statusLabel;
        JComboBox<Object> comboBox;
        public LocalGameGUI(){
            super();
            statusLabel = new JLabel("Idle");
            comboBox = new JComboBox(Controller.GameMode.values());
            init();
        }
        @Override
        protected void init(){
            super.init();
<<<<<<< Updated upstream
<<<<<<< Updated upstream
            boardPanel.addClickListener((x,y) ->
                    boardPanel.setRecentPlace(controller.getRecentPlace())
            );
=======
=======
>>>>>>> Stashed changes
            boardPanel.addClickListener((x,y) -> {
                boardPanel.setRecentPlace(controller.getRecentPlace());
                Player tmp = controller.getCurrentPlayer();
                statusLabel.setText(String.format("Turn : %s (%s)", tmp, tmp.getId()));
            });
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
        }
        protected void play(){
            if(boardPanel.isUnlocked()){
                int out = JOptionPane.showConfirmDialog(this,"Confirm Restart");
                if(out != 0) return;
            }
            JOptionPane.showMessageDialog(this,"Game started");
            controller.setDefaultHumanPlayers();
            controller.setStartingPlayer(controller.getPlayer());
            controller.startGame();
            boardPanel.unlockBoard();
            boardPanel.reset();
            statusLabel.setText(String.format("Turn : %s (%s)",controller.getCurrentPlayer(),controller.getCurrentPlayer().getId()));
        }
        @Override
        protected void setToolBar(JToolBar toolBar){
            JButton lan = createCustomButton(null,"Not Implemented yet",RESOURCE_PATH + "wifi_icon.gif");
            toolBar.add(lan);
            JButton play = createCustomButton(null,"Start Game, restart's game if pressed mid game",RESOURCE_PATH + "play_button.gif");
            toolBar.add(play);
        }
        @Override
        protected void setTopPanel(JPanel panel){
            panel.setPreferredSize(new Dimension(WIDTH,60));
            panel.setMinimumSize(new Dimension(WIDTH,60));
            SpringLayout layout = new SpringLayout();
            panel.setLayout(layout);

            JButton play = new JButton("Play");
            JLabel label = new JLabel("Strategies : ");
            label.setPreferredSize(
                    new Dimension(
                            (int)label.getPreferredSize().getWidth(),
                            (int)comboBox.getPreferredSize().getHeight()));
            panel.add(play);
            panel.add(label);
            panel.add(comboBox);

            int pad = 15;
            layout.putConstraint(SpringLayout.WEST,play,pad,SpringLayout.WEST,panel);
            layout.putConstraint(SpringLayout.EAST,label,-pad + 10,SpringLayout.WEST,comboBox);
            layout.putConstraint(SpringLayout.EAST,comboBox,-pad,SpringLayout.EAST,panel);

            pad = 10;
            layout.putConstraint(SpringLayout.SOUTH,play,-pad,SpringLayout.SOUTH,panel);
            layout.putConstraint(SpringLayout.SOUTH,label,-pad,SpringLayout.SOUTH,panel);
            layout.putConstraint(SpringLayout.SOUTH,comboBox,-pad,SpringLayout.SOUTH,panel);

            play.addActionListener(e -> play());

            comboBox.addActionListener(e -> System.out.println(comboBox.getSelectedItem()));
        }
        @Override
        protected void setBottomPanel(JPanel panel){
            panel.setPreferredSize(new Dimension(WIDTH,20));
            SpringLayout layout = new SpringLayout();
            panel.setLayout(layout);
            panel.add(statusLabel);

            layout.putConstraint(SpringLayout.WEST,statusLabel,15,SpringLayout.WEST,panel);
            layout.putConstraint(SpringLayout.NORTH,statusLabel,0,SpringLayout.NORTH,panel);
        }
    }
    private static class OnlineHttpGameGUI extends LocalGameGUI{
        private JSONObject jsonObject;
        private static String ENDPOINT = "http://omok.atwebpages.com";
        private static String INFO_ENDPOINT = ENDPOINT + "/info";
        private static String NEW_GAME_ENDPOINT = ENDPOINT + "/new/?strategy=%s";
        private static String PLAY_ENDPOINT = ENDPOINT + "/play/?pid=%s&x=%s&y=%s";
        private static ExecutorService executorService = Executors.newFixedThreadPool(3);
        public OnlineHttpGameGUI(){
            super();
            jsonObject = new JSONObject();
        }
        @Override
        protected void setupPlayAction(){
            boardPanel.addClickListener((x,y) -> {
                Player tmp = controller.getCurrentPlayer();
                controller.placeStone(x,y);
                statusLabel.setText(String.format("Turn : %s (%s)",
                        tmp,tmp.getId()));
                executorService.submit(() -> {
                    boardPanel.lockBoard();
                    JSONObject obj = new JSONObject(Requests.sendRequest(
                            String.format(PLAY_ENDPOINT,jsonObject.get("pid"),x,y)
                    ));
                    if(!obj.getBoolean("response")){
                        JOptionPane.showMessageDialog(this,obj.getString("reason"));
                        boardPanel.unlockBoard();
                        return;
                    }
                    announceWinner();
                    JSONObject moveObj = obj.getJSONObject("move");
                    controller.placeStone(moveObj.getInt("x"),moveObj.getInt("y"));
                    statusLabel.setText(String.format("Turn : %s (%s)",
                            tmp,tmp.getId()));
                    boardPanel.setRecentPlace(controller.getRecentPlace());
                    boardPanel.unlockBoard();
                    announceWinner();
                });

            });
        }
        protected void setupComboBox(){
            JSONObject object = new JSONObject(Requests.sendRequest(INFO_ENDPOINT));
            JSONArray arr = object.getJSONArray("strategies");
            comboBox.removeAllItems();
            for(int i = 0; i < arr.length(); i++){
                comboBox.addItem(arr.get(i));
            }
        }
        protected void play(){
            if(boardPanel.isUnlocked()){
                int out = JOptionPane.showConfirmDialog(this,"Confirm Restart");
                if(out != 0) return;
            }
            executorService.submit(() -> {
                JSONObject obj = new JSONObject(Requests.sendRequest(
                        String.format(NEW_GAME_ENDPOINT,comboBox.getSelectedItem())));
                if(obj.getBoolean("response")){
                    jsonObject.put("pid",obj.getString("pid"));
                    JOptionPane.showMessageDialog(this,"Game has Started.");
                    boardPanel.unlockBoard();
                }
                else{
                    JOptionPane.showMessageDialog(this,obj.getString("reason"));
                }
            });
            HumanPlayer player = new HumanPlayer("Player");
            player.setId(Player.ID.BLACK);
            HumanPlayer bot = new HumanPlayer("Bot");
            bot.setId(Player.ID.WHITE);
            controller.setPlayers(player,bot);
            controller.setStartingPlayer(controller.getPlayer());
            controller.startGame();
            boardPanel.reset();
            statusLabel.setText(String.format("Turn : %s (%s)",
                    controller.getCurrentPlayer(),controller.getCurrentPlayer().getId()));
        }

        @Override
        protected void setTopPanel(JPanel panel) {
            super.setTopPanel(panel);
            setupComboBox();
        }
    }
<<<<<<< Updated upstream
<<<<<<< Updated upstream
    private static class OnlineHttpGameGUI extends LocalGameGUI{
        private JSONObject jsonObject;
        private static String ENDPOINT = "http://omok.atwebpages.com";
        private static String INFO_ENDPOINT = ENDPOINT + "/info";
        private static String NEW_GAME_ENDPOINT = ENDPOINT + "/new/?strategy=%s";
        private static String PLAY_ENDPOINT = ENDPOINT + "/play/?pid=%s&x=%s&y=%s";
        private static ExecutorService executorService = Executors.newFixedThreadPool(3);
        public OnlineHttpGameGUI(){
            super();
            jsonObject = new JSONObject();
        }
        @Override
        protected void setupPlayAction(){
            boardPanel.addClickListener((x,y) -> {
                controller.placeStone(x,y);
                executorService.submit(() -> {
                    boardPanel.lockBoard();
                    JSONObject obj = new JSONObject(Requests.sendRequest(
                            String.format(PLAY_ENDPOINT,jsonObject.get("pid"),x,y)
                    ));
                    if(!obj.getBoolean("response")){
                        controller.getBoard().placeStone(x,y,null); /** move wasn't acknowledged */
                        controller.switchPlayer(); /** revert back to player */
                        boardPanel.unlockBoard();
                        return;
                    }
                    announceWinner();
                    JSONObject moveObj = obj.getJSONObject("move");
                    controller.placeStone(moveObj.getInt("x"),moveObj.getInt("y"));
                    boardPanel.setRecentPlace(controller.getRecentPlace());
                    boardPanel.unlockBoard();
                    announceWinner();
                });

            });
        }
        protected void setupComboBox(){
            JSONObject object = new JSONObject(Requests.sendRequest(INFO_ENDPOINT));
            JSONArray arr = object.getJSONArray("strategies");
            comboBox.removeAllItems();
            for(int i = 0; i < arr.length(); i++){
                comboBox.addItem(arr.get(i));
            }
        }
        protected void play(){
            if(boardPanel.isUnlocked()){
                int out = JOptionPane.showConfirmDialog(this,"Confirm Restart");
                if(out != 0) return;
            }
            executorService.submit(() -> {
                JSONObject obj = new JSONObject(Requests.sendRequest(
                        String.format(NEW_GAME_ENDPOINT,comboBox.getSelectedItem())));
                if(obj.getBoolean("response")){
                    jsonObject.put("pid",obj.getString("pid"));
                    JOptionPane.showMessageDialog(this,"Game has Started.");
                    boardPanel.unlockBoard();
                }
                else{
                    JOptionPane.showMessageDialog(this,obj.getString("reason"));
                }
            });
            controller.setDefaultHumanPlayers();
            controller.setStartingPlayer(controller.getPlayer());
            controller.startGame();
            boardPanel.reset();
            statusLabel.setText(String.format("Turn : %s (%s)",
                    controller.getCurrentPlayer(),controller.getCurrentPlayer().getId()));
        }

        @Override
        protected void setTopPanel(JPanel panel) {
            super.setTopPanel(panel);
            setupComboBox();
        }
    }
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
    private static class OnlineSocketGameGUI extends GameGUI {
        RunnableNetworkGUI networkGUI;
        JLabel statusLabel;
        int port;
        public OnlineSocketGameGUI(int port){
            this.port = port;
            init();
        }
        public OnlineSocketGameGUI(){
            this(8000);
        }
        @Override
        protected void init(){
            networkGUI = new RunnableNetworkGUI(this.port);
            networkGUI.addMessageListener(this::onReceivedMessage);
            statusLabel = new JLabel("Idle (Disconnected)");
            boardPanel.addClickListener((x,y) -> {
                controller.placeStone(x,y);
                networkGUI.getAdapter().writeMove(x,y);
                boardPanel.setRecentPlace(controller.getRecentPlace());
                boardPanel.lockBoard();
                networkGUI.printToDisplay(" < " + RunnableNetworkGUI.parseToPrint(NetworkAdapter.MessageType.MOVE,x,y) + "\n",true);
                statusLabel.setText(boardPanel.isUnlocked()?"Your turn.":"Opponent's turn.");
            });
            networkGUI.addConnectionEventListener(e -> statusLabel.setText("Idle (" + (e?"Connected":"Disconnected") + ")"));
            super.init();
        }
        protected void play(){
            // TODO : ask network if network is connected
            if(!networkGUI.isConnected()){
                JOptionPane.showConfirmDialog(this,"Not Connected to client!","Error",JOptionPane.DEFAULT_OPTION,JOptionPane.ERROR_MESSAGE);
                return;
            }
            NetworkAdapter adapter = networkGUI.getAdapter();
            adapter.writePlay();
        }
        protected void onReceivedMessage(NetworkAdapter.MessageType type, int x, int y){
            NetworkAdapter adapter = networkGUI.getAdapter();
            switch (type){
                case PLAY -> {
                    /** opponent is requesting a new game */
                    Object[] options = {"Accept(First)","Accept", "Deny"};
                    int opt = JOptionPane.showOptionDialog(this,
                            "Client is requesting to play a new game.",
                            "Play Request",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            options,
                            options[1]);
                    switch (opt){
                        case 0 -> {
                            boardPanel.reset();
                            boardPanel.unlockBoard();
                            controller.setDefaultHumanPlayers();
                            controller.setStartingPlayer(controller.getPlayer());
                            controller.startGame();
                            adapter.writePlayAck(true,false);
                        }
                        case 1 -> {
                            boardPanel.reset();
                            controller.setDefaultHumanPlayers();
                            controller.setStartingPlayer(controller.getOpponent());
                            controller.startGame();
                            adapter.writePlayAck(true,true);
                        }
                        case 2 -> {
                            adapter.writePlayAck(false,false);
                            return;
                        }
                    }

                }
                case PLAY_ACK -> {
                    if(x == 0){
                        /** request was denied */
                        JOptionPane.showConfirmDialog(this,"Request was denied.","Message",JOptionPane.DEFAULT_OPTION,JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    boardPanel.reset();
                    controller.setDefaultHumanPlayers();
                    if(y == 1){
                        controller.setStartingPlayer(controller.getOpponent());
                        boardPanel.unlockBoard();
                    }
                    else{
                        controller.setStartingPlayer(controller.getPlayer());
                    }
                    controller.startGame();
                }
                case MOVE -> {
                    if(!controller.placeStone(x,y)) return;
                    adapter.writeMoveAck(x,y);
                    networkGUI.printToDisplay(
                            " < " + RunnableNetworkGUI.parseToPrint(NetworkAdapter.MessageType.MOVE_ACK,x,y) +"\n",
                            true);
                    boardPanel.setRecentPlace(controller.getRecentPlace());
                    boardPanel.unlockBoard();
                    boardPanel.checkWinningRow();
                    announceWinner();
                }
                case MOVE_ACK -> {
                    return;
                }
                case CLOSE -> {
                    boardPanel.lockBoard();
                    adapter.close();
                }
                case QUIT -> {
                    boardPanel.lockBoard();
                    JOptionPane.showConfirmDialog(this,"Opponent has exited the game.","Info",JOptionPane.DEFAULT_OPTION,JOptionPane.INFORMATION_MESSAGE);
                    boardPanel.reset();
                }
            }
            if(networkGUI.isConnected())
                statusLabel.setText(boardPanel.isUnlocked()?"Your turn.":"Opponent's turn.");
        }
        @Override
        protected void setMenu(JMenuBar menu){
            super.setMenu(menu);
            // game options
            JMenu gameMenu = new JMenu("Game");
            JMenuItem play = new JMenuItem("Play"),
                    restart = new JMenuItem("Restart");
            play.addActionListener(this::startGame);
            play.setToolTipText("Start Game; Restart's game if pressed mid game");
            restart.addActionListener(this::startGame);
            gameMenu.add(play);
            gameMenu.add(restart);
            menu.add(gameMenu);
        }
        @Override
        protected void setToolBar(JToolBar toolBar){
            JButton pair = createCustomButton(null,"Opens setting to pair with others.",RESOURCE_PATH + "paired.gif");
            JButton play = createCustomButton(null,"Start Game, restart's game if pressed mid game",RESOURCE_PATH + "play_button.gif");
            toolBar.add(pair);
            toolBar.add(play);

            play.addActionListener(e -> play());
            pair.addActionListener(e -> viewNetworkGUI());
        }
        @Override
        protected void setTopPanel(JPanel panel) {
            panel.setPreferredSize(new Dimension(WIDTH,60));
            panel.setMinimumSize(new Dimension(WIDTH,60));
            JButton play = new JButton("Play");
            JButton pair = new JButton("Pair");

            SpringLayout layout = new SpringLayout();
            panel.setLayout(layout);

            panel.add(play);
            panel.add(pair);
            panel.add(statusLabel);

            networkGUI.addConnectionEventListener(connected -> pair.setText(connected?"Paired...":"Pair"));

            int pad = 15;

            layout.putConstraint(SpringLayout.WEST,play,pad,SpringLayout.WEST,panel);
            layout.putConstraint(SpringLayout.WEST,pair,pad-10,SpringLayout.EAST,play);

            layout.putConstraint(SpringLayout.NORTH,play,pad-5,SpringLayout.NORTH,panel);
            layout.putConstraint(SpringLayout.NORTH,pair,pad-5,SpringLayout.NORTH,panel);

//            layout.putConstraint(SpringLayout.NORTH,statusLabel,pad,SpringLayout.SOUTH,play);
            layout.putConstraint(SpringLayout.WEST,statusLabel,pad,SpringLayout.WEST,panel);
            layout.putConstraint(SpringLayout.NORTH,statusLabel,40,SpringLayout.NORTH,panel);

            play.addActionListener(e -> play());

            pair.addActionListener(e -> viewNetworkGUI());
        }
        @Override
        protected void setBottomPanel(JPanel panel) {
            panel.setPreferredSize(new Dimension(WIDTH,10));
        }
        protected void viewNetworkGUI(){
            if(networkGUI.isVisible()) return;
            SwingUtilities.invokeLater(() -> networkGUI.setVisible(true));
        }
    }
}