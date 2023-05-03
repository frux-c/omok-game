package omok.console;

import omok.game.Board;
import omok.game.Controller;
import omok.game.HumanPlayer;
import omok.game.Player;

import java.io.*;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public abstract class GameConsole {
    Controller controller;
    BufferedReader in;
    PrintWriter out;
    /**
     Initializes a new instance of the GameConsole class with the standard input and output streams.
    */
    public GameConsole(){
        this(System.in,System.out);
    }
    /**
     Initializes a new instance of the GameConsole class with the specified input and output streams.
     @param input The input stream to read from.
     @param output The output stream to write to.
     */
    public GameConsole(InputStream input, OutputStream output){
        this.in = new BufferedReader(new InputStreamReader(input));
        this.out = new PrintWriter(new OutputStreamWriter(output));
        this.controller = new Controller();
        setupPlayers(this.controller);
    }
    /**
     Abstract method to be implemented by derived classes that sets up the players for the game.
     @param controller The controller object that manages the game logic.
     */
    protected abstract void setupPlayers(Controller controller);
    /**
     Parses the input string to a board place object.
     @param input The string to parse.
     @return The corresponding board place object or null if the input is invalid.
     */
    public Board.Place parseInput(String input){
        try{
            input = input.toLowerCase(Locale.ROOT);
            char x = input.charAt(0), y = input.charAt(1);
            if(x < 'a' || x > 'o') return null;
            return new Board.Place(x - 'a', Integer.parseInt(""+y)-1);
        }
        catch (StringIndexOutOfBoundsException | NumberFormatException e){
            return null;
        }
    }
    /**
     Converts the board object to a string representation.
     @param board The board to convert.
     @return The string representation of the board.
     */
    public String boardToString(Board board){
        List<Board.Place> tmp = (List<Board.Place>)board.winningRow();
        HashSet<Board.Place> winRow = tmp != null?new HashSet<Board.Place>((List)board.winningRow()):null;

        StringBuffer buffer = new StringBuffer();
        buffer.append("   ");
        for (int i = 0; i < board.size(); i++)
            buffer.append((i + 1) + (i>=9?" ":"  "));
        buffer.append("\n");
        int col = 'A';
        Board.Place place = controller.getRecentPlace();
        for (int i = 0; i < board.size(); i++) {
            buffer.append((char) (col++));
            for (int j = 0; j < board.size(); j++) {
                String cellValue = "*";
                if (board.playerAt(i, j) != null) {
                    cellValue = board.playerAt(i, j).getId() == Player.ID.WHITE ? "O" : "X";
                }
                if ((winRow != null && winRow.contains(new Board.Place(i, j))) || (place != null && place.x == i && place.y == j)) {
                    cellValue = "@";
                }
                buffer.append("  " + cellValue);
            }
            buffer.append("\n");
        }
        return (controller.getCurrentPlayer()==controller.getPlayer()?"Your turn.":"Opponent's turn.") + "\n" + buffer;
    }

    /**
     *
     * @param controller
     */
    protected abstract void play(Controller controller);

}
