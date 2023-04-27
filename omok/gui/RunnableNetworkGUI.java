package omok.gui;

import omok.net.NetworkAdapter;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.LinkedList;
import java.util.List;

public class RunnableNetworkGUI{
    @FunctionalInterface
    public interface ConnectionEventListener{
        void event(boolean connected);
    }
    private NetworkAdapter adapter;
    private int port;
    private ServerSocket server;
    private NetworkGUI ui;
    private PrintWriter out;
    private BufferedReader in;
    private JDialog waitingPane;
    private List<NetworkAdapter.MessageListener> messageListeners;
    private List<ConnectionEventListener> connectionEventListeners;
    private boolean isConnected;
    public RunnableNetworkGUI(){
        this(8000);
    }
    public RunnableNetworkGUI(int port){
        this.port = port;
        this.ui = new NetworkGUI();
        this.messageListeners = new LinkedList<>();
        this.connectionEventListeners = new LinkedList<>();
        init();
    }
//    public void sendMessage(String msg){
//        if(out == null) return;
//        ui.printToDisplay("< " + msg + "\n", true);
//        out.println(msg);
//        out.flush();
//    }
    private void init(){
        /** create custom jpane to load */
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        JOptionPane pane = new JOptionPane();
        pane.setMessage("Waiting on server to accept.");
        JButton obj = new JButton("Cancel");
        pane.setOptions(new Object[]{obj});
        pane.add(bar,1);
        waitingPane = pane.createDialog(ui,"Connecting ...");
        obj.addActionListener(e -> waitingPane.setVisible(false));

        ui.addConnectClickListeners(this::actionConnect);
        ui.addDisconnectClickListeners(this::actionDisconnect);
        ui.addCloseClickListeners(e -> ui.setVisible(false));

        addMessageListener(((type, x, y) -> {
            ui.printToDisplay(" > " + parseToPrint(type,x,y) + "\n",true);
            if(type.equals(NetworkAdapter.MessageType.CLOSE)) {
                out = null;
                in = null;
                ui.setToDisconnected();
                if (server.isClosed()) {
                    startServer();
                }
                isConnected = false;
                connectionEventListeners.forEach(event -> event.event(isConnected));
                JOptionPane.showConfirmDialog(ui, "Opponent has disconnected.", "Event", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE);
            }
        }));

        startServer();

    }
    public static String parseToPrint(NetworkAdapter.MessageType type, int x, int y){
        String strFormat = "%s:%d,%d";
        switch (type){
            case PLAY_ACK -> {
                return String.format(strFormat,NetworkAdapter.MessageType.PLAY_ACK.toString().toLowerCase(),x,y);
            }
            case MOVE -> {
                return String.format(strFormat,NetworkAdapter.MessageType.MOVE.toString().toLowerCase(),x,y);
            }
            case MOVE_ACK -> {
                return String.format(strFormat,NetworkAdapter.MessageType.MOVE_ACK.toString().toLowerCase(),x,y);
            }
            default -> {
                return type.toString().toLowerCase() + ":";
            }
        }
    }
    private void setNetworkAdapter(Socket socket){
        adapter = new NetworkAdapter(socket);
        adapter.setMessageListener((type,x,y) -> messageListeners.forEach(e -> e.messageReceived(type,x,y)));
        adapter.receiveMessagesAsync();
    }
    private void startServer(){
        new Thread(() -> {
            try {
                server = new ServerSocket(port);
                ui.printToDisplay("Server started on port " + port + ".\n",false);

                while(!server.isClosed()){
                    Socket socket = server.accept();

                    /** if already connected to a client decline*/
                    if(out != null) {
                        declineRequest(socket);
                        continue;
                    }

                    int i = JOptionPane.showConfirmDialog(
                            ui,
                            String.format("\"%s\" is requesting to connect?",
                                    socket.getInetAddress().getHostName()),
                            "Connection Request",JOptionPane.OK_CANCEL_OPTION);
                    if(i == 0){
                        /** if accepted */
                        acceptRequest(socket);
                        ui.setToConnected();
                        isConnected = true;
                        connectionEventListeners.forEach(event -> event.event(isConnected));
                    }
                    else{
                        declineRequest(socket);
                        ui.setToDisconnected();
                        isConnected = false;
                        connectionEventListeners.forEach(event -> event.event(isConnected));
                    }
                }
            } catch (Exception e) {
//                e.printStackTrace();
            }
            ui.printToDisplay("Server Stopped.\n",false);
        }).start();
    }
    private void acceptRequest(Socket socket) {
        ui.printToDisplay(socket.getInetAddress().getHostName() + " has connected.\n",true);
        try{
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()));
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            setNetworkAdapter(socket);

            /** ping accepted message */
            out.println("Welcome " + socket.getInetAddress().getHostName());
            out.flush();

//            listenIncomingMessage();
        }catch (IOException e){e.printStackTrace();}
    }
    private void declineRequest(Socket socket){
        try{
            socket.close();
        }catch (IOException e){e.printStackTrace();}
    }
    private void actionConnect(ActionEvent e) {
        Socket socket;
        try {
            socket = new Socket(ui.getIP(), Integer.parseInt(ui.getPort()));
        }
        catch (NumberFormatException e2){
            JOptionPane.showConfirmDialog(ui,"Invalid Port \"" + ui.getPort() + "\".","Error",JOptionPane.DEFAULT_OPTION,JOptionPane.ERROR_MESSAGE);
            return;
        }
        catch (IOException e2){
            JOptionPane.showConfirmDialog(ui,e2.getMessage() + ".","Error",JOptionPane.DEFAULT_OPTION,JOptionPane.ERROR_MESSAGE);
            return;
        }

        Socket finalSocket = socket;
        new Thread(() -> {
            SwingUtilities.invokeLater(() -> waitingPane.setVisible(true));
            try {
                /** setup input and output stream */
                out = new PrintWriter(new OutputStreamWriter(finalSocket.getOutputStream()));
                in = new BufferedReader(new InputStreamReader(finalSocket.getInputStream()));

                /** thead to wait for client to send a message */
                String msg;
                while((msg = in.readLine()) != null){
                    if(msg.length() > 0){
                        waitingPane.setVisible(false);
                        printToDisplay(" > " + msg + "\n",true);
                        break;
                    }
                    if(!waitingPane.isVisible()){
                        /** if manually cancelled to connect */
                        return;
                    }
                    if(finalSocket.isClosed()){
                        waitingPane.setVisible(false);
                        JOptionPane.showConfirmDialog(ui,"Opponent has declined.","Error",JOptionPane.DEFAULT_OPTION,JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                /** close server */
                server.close();
                waitingPane.setVisible(false);
                setNetworkAdapter(socket);
                ui.setToConnected();
                isConnected = true;
                connectionEventListeners.forEach(event -> event.event(isConnected));

            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }).start();
    }
    private void actionDisconnect(ActionEvent e){
        /** confirm disconnect */
        int opt = JOptionPane.showConfirmDialog(ui,
                "Confirm Disconnect?",
                "Connected", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if(opt != 0) return;

        /** announce exit */
        out.println(NetworkAdapter.MessageType.CLOSE);
        out.flush();

        /** close streams */
        try{
            out.close();
            in.close();
            out = null;
            in = null;
        }
        catch (IOException e2){
            e2.printStackTrace();
        }

        /** start server again */
        if(server.isClosed()){
            startServer();
        }
        ui.setToDisconnected();
        isConnected = false;
        connectionEventListeners.forEach(event -> event.event(isConnected));
    }
    public void addMessageListener(NetworkAdapter.MessageListener listener){
        messageListeners.add(listener);
    }
    public void addConnectionEventListener(ConnectionEventListener listener){
        connectionEventListeners.add(listener);
    }
    public NetworkAdapter getAdapter(){
        return adapter;
    }
    public void printToDisplay(String msg,boolean append){
        ui.printToDisplay(msg,append);
    }
//    private void listenIncomingMessage(){
//        new Thread(() -> {
//            String msg;
//            try {
//                while (in != null && (msg = in.readLine()) != null){
//                    if(msg.equals(Message.EXIT.toString())){
//                        in.close();
//                        out.close();
//                        in = null;
//                        out = null;
//                        ui.setToDisconnected();
//                        if(server.isClosed()){
//                            startServer();
//                        }
//                        JOptionPane.showConfirmDialog(ui,"Opponent has disconnected.","Event",JOptionPane.DEFAULT_OPTION,JOptionPane.INFORMATION_MESSAGE);
//                        break;
//                    }
//                    ui.printToDisplay("> " + msg + "\n",true);
//                    String finalMsg = msg;
//                    messageListeners.forEach(listener -> listener.onMessage(finalMsg));
//                }
//            }
//            catch (IOException e){
////                e.printStackTrace();
//            }
//        }).start();
//    }
    public boolean isVisible(){
        return ui.isVisible();
    }
    public void setVisible(boolean visible){
        ui.setVisible(visible);
    }
    public boolean isConnected(){
        return isConnected;
    }
    public void start(){SwingUtilities.invokeLater(()-> ui.setVisible(true));
    }
    public static void main(String ... args){
        new RunnableNetworkGUI().start();
    }
}
