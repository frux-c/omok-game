package omok.game;
public class BotPlayer extends Player{
    public enum BotType{
        RANDOM,
        SMART;
    }
    Board board;
    BotPlayer(String name, Board board){
        super(name);
        this.board = board;
    }
    @Override
    public Board.Place playMove() {
        return null;
    }
}
