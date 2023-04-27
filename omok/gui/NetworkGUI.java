package omok.gui;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.DefaultCaret;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.URL;
import java.net.UnknownHostException;

public class NetworkGUI extends JFrame {

    final private JTextField playerHostField,
            ipField,
            portField,
            opponentHostField,
            opponentPortField;
    final private JTextArea displayArea;
    final private JScrollPane displayAreaWrap;
    final private JButton connectButton, disconnectButton, closeButton;
    final private JLabel playerHostLabel,
        ipLabel,
        playerPortLabel,
        opponentPortLabel,
        opponentHostLabel;
    private JLabel pairedIconLabel;
    final private ImageIcon pairedIcon;
    final public static int HEIGHT = 500, WIDTH = 300, COLUMN = 30, PANEL_HEIGHT = 120;
    final public static int PORT = 8000;

    public NetworkGUI(){
        setTitle("Omok");
        setSize(new Dimension(WIDTH,HEIGHT));
        setResizable(false);
        setLayout(new BoxLayout(this.getContentPane(),BoxLayout.Y_AXIS));

        /** init labels */
        playerHostLabel = new JLabel("Host Name:");
        ipLabel = new JLabel("IP number:");
        playerPortLabel = new JLabel("Port number:");
        opponentPortLabel = new JLabel("Port number:");
        opponentHostLabel = new JLabel("Host name/IP:");

        /** init fields */
        playerHostField = new JTextField(COLUMN);
        playerHostField.setEditable(false);
        ipField = new JTextField(COLUMN);
        ipField.setEditable(false);
        portField = new JTextField(COLUMN);
        portField.setEditable(false);
        opponentHostField = new JTextField(COLUMN);
        opponentPortField = new JTextField(COLUMN);
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setLineWrap(true);
        displayAreaWrap = new JScrollPane(displayArea,JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        DefaultCaret caret = (DefaultCaret) displayArea.getCaret();
        caret.setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);

        /** init buttons */
        connectButton = new JButton("Connect");
        disconnectButton = new JButton("Disconnect");
        disconnectButton.setEnabled(false);
        closeButton = new JButton("Close");

        /** init icon */
        pairedIcon = new ImageIcon(GameGUI.RESOURCE_PATH + "paired.gif");

        /** add components */
        playerPanel();
        opponentPanel();
        miscellaneousPanel();

        pack();
    }
    private void playerPanel(){
        try {
            /** can work on multiple os */
            playerHostField.setText(InetAddress.getLocalHost().getHostName());
        }catch (UnknownHostException e){}
        ipField.setText(getCurrentIp());
        portField.setText("" + PORT);
        JPanel panel = new JPanel();
        TitledBorder border = new TitledBorder("Player");
        border.setBorder(BorderFactory.createEtchedBorder());
        panel.setBorder(border);
        panel.setLayout(new GridLayout(3,1));
        panel.add(createCustomGroup(playerHostLabel,playerHostField));
        panel.add(createCustomGroup(ipLabel,ipField));
        panel.add(createCustomGroup(playerPortLabel,portField));

        Color color = new Color(getBackground().getRGB());
        playerHostField.setBackground(color);
        ipField.setBackground(color);
        portField.setBackground(color);
        panel.setPreferredSize(new Dimension(WIDTH,PANEL_HEIGHT));
        add(panel);
    }
    private void opponentPanel(){
        JPanel panel = new JPanel();
        TitledBorder border = new TitledBorder("Opponent");
        border.setBorder(BorderFactory.createEtchedBorder());
        panel.setBorder(border);
        panel.setLayout(new GridLayout(3,1));
        panel.add(createCustomGroup(opponentHostLabel,opponentHostField));
        panel.add(createCustomGroup(opponentPortLabel,opponentPortField));

        opponentHostField.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED));
        opponentPortField.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED));

        JPanel buttonPanel = new JPanel();
        SpringLayout layout = new SpringLayout();
        buttonPanel.setLayout(layout);

        buttonPanel.add(connectButton);
        pairedIconLabel = new JLabel(new ImageIcon(GameGUI.scaleImage(pairedIcon.getImage(),0.55f)));
        pairedIconLabel.setEnabled(false);
        buttonPanel.add(pairedIconLabel);
        buttonPanel.add(disconnectButton);

        int padding = 5;
        layout.putConstraint(SpringLayout.WEST,connectButton,padding,SpringLayout.WEST,buttonPanel);
        layout.putConstraint(SpringLayout.WEST,pairedIconLabel,padding,SpringLayout.EAST,connectButton);
        layout.putConstraint(SpringLayout.WEST,disconnectButton,padding,SpringLayout.EAST,pairedIconLabel);
        layout.putConstraint(SpringLayout.NORTH,pairedIconLabel,padding,SpringLayout.NORTH,buttonPanel);

        panel.add(buttonPanel);
        panel.setPreferredSize(new Dimension(WIDTH,PANEL_HEIGHT));
        add(panel);
    }
    private void miscellaneousPanel(){
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.add(displayAreaWrap,BorderLayout.CENTER);
        panel.setBorder(new EmptyBorder(0,2,0,2));
        displayAreaWrap.setBorder(BorderFactory.createEtchedBorder());
        displayAreaWrap.setPreferredSize(new Dimension(displayAreaWrap.getWidth(),200));
        JPanel buttonPanel = new JPanel();
        SpringLayout layout = new SpringLayout();
        buttonPanel.setLayout(layout);
        buttonPanel.add(closeButton);
        buttonPanel.setMaximumSize(new Dimension(WIDTH,30));
        buttonPanel.setPreferredSize(new Dimension(WIDTH,30));
        layout.putConstraint(SpringLayout.EAST,closeButton,-5,SpringLayout.EAST,buttonPanel);
        add(panel);
        add(buttonPanel);
    }
    private JPanel createCustomGroup(JComponent label, JComponent field){
        JPanel panel = new JPanel();
        int padding = 5;
        int top_padding = padding * 2;
        int margin = 25;
        label.setFont(new Font("Arial",Font.BOLD,12));
        panel.setPreferredSize(new Dimension(WIDTH-margin,margin));
        SpringLayout layout = new SpringLayout();
        panel.setLayout(layout);

        panel.add(label);
        panel.add(field);

        layout.putConstraint(SpringLayout.NORTH,field,top_padding,SpringLayout.NORTH,panel);
        layout.putConstraint(SpringLayout.NORTH,label,top_padding,SpringLayout.NORTH,panel);

        layout.putConstraint(SpringLayout.EAST,panel,padding,SpringLayout.EAST,field);
        layout.putConstraint(SpringLayout.EAST,label,-5,SpringLayout.WEST,field);
        layout.putConstraint(SpringLayout.WEST,field,85,SpringLayout.WEST,panel);

        return panel;
    }
    public void setToConnected(){
        connectButton.setEnabled(false);
        disconnectButton.setEnabled(true);
        pairedIconLabel.setEnabled(true);
    }
    public void setToDisconnected(){
        connectButton.setEnabled(true);
        disconnectButton.setEnabled(false);
        pairedIconLabel.setEnabled(false);
    }
    public void printToDisplay(String msg, boolean append){
        if(append) displayArea.append(msg);
        else displayArea.setText(msg);
    }
    public void addConnectClickListeners(ActionListener e){
        connectButton.addActionListener(e);
    }
    public void addDisconnectClickListeners(ActionListener e){
        disconnectButton.addActionListener(e);
    }
    public void addCloseClickListeners(ActionListener e){closeButton.addActionListener(e);}
    public String getIP(){
        return opponentHostField.getText();
    }
    public String getPort(){
        return opponentPortField.getText();
    }
    public void setPortField(int port){
        this.portField.setText(""+port);
    }
    public static String getCurrentIp(){
        try {
            URL url = new URL("https://checkip.amazonaws.com");
            BufferedReader in = new BufferedReader(new InputStreamReader(url.openStream()));
            String ip = in.readLine();
            in.close();
            return ip;
        }
        catch (IOException e){e.printStackTrace();}
        return "Not Connected to Internet";
    }
    public static void main(String ... args){
        SwingUtilities.invokeLater(() -> new NetworkGUI().setVisible(true));
    }
}
