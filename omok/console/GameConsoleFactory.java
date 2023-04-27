package omok.console;

import omok.game.Board;
import omok.game.Controller;
import omok.game.HumanPlayer;

import java.io.IOException;

public class GameConsoleFactory {
    private static class GameConsoleLocal extends GameConsole{
        protected Board.Place playMove(){
            out.print("Play move [ex. A5]: ");
            out.flush();
            try{
                String input = GameConsoleLocal.this.in.readLine();
                out.println("\n");
                out.flush();
                Board.Place loc = parseInput(input);
                return loc;
            }
            catch (IOException e){
                return null;
            }
        }
        @Override
        protected void setupPlayers(Controller controller){
            HumanPlayer player = new HumanPlayer("Player") {
                @Override
                public Board.Place playMove() {
                    return GameConsoleLocal.this.playMove();
                }
            };
            HumanPlayer opponent = new HumanPlayer("Opponent") {
                @Override
                public Board.Place playMove() {
                    return GameConsoleLocal.this.playMove();
                }
            };
            controller.setPlayers(player,opponent);
        }
        @Override
        public void play(Controller controller) {
            controller.setStartingPlayer(controller.getPlayer());
            while(controller.getWinner() == null){
                /** print board */
                out.println(boardToString(controller.getBoard()));
                out.flush();
                /** ask for player to play */
                Board.Place place =  controller.getPlayer().playMove();

                /** validate play */
                if(place == null) {
                    out.println("Invalid input");
                    out.flush();
                    continue;
                }
                if(!controller.placeStone(place.x,place.y)){
                    out.println("Invalid coordinate!");
                    out.flush();
                }
            }
            out.println(boardToString(controller.getBoard()));
            out.println(controller.getWinner() + " has won!");
            out.flush();
        }
    }
//    private static class GameConsoleOnline extends GameConsole{
//
//    }
}
