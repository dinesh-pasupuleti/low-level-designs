

class Spot{
    private Piece piece;
    private int x;
    private int y;
    
    public int getX(){
        return x;
    }
    
    public int getY(){
        return x;
    }
    
    public Piece getPiece(){
        return this.piece;
    }

    public void setPiece(Piece p){
        this.piece = p;
    }
}

abstract class Piece{
    private boolean isWhite;
    private boolean killed;
abstract boolean canMove(Spot spot, Spot start, Spot end);
    
}

class King extends Piece{
    @Override
    public boolean canMove(Spot spot, Spot start, Spot end){
        
        if (end.getPiece().isWhite() == this.isWhite()) {
            return false;
        }
        
        int diffX = Math.abs(spot.getX() - end.getX());
        int diffY = Math.abs(spot.getY() - end.getY());
        
        if (x + y == 1) {
            // check if this move will not result in the king
            // being attacked if so return true
            return true;
        }
        return false;
    }
}

// other pieces

class Board{
    Spot [][] boxes;
    
    public Board(){
        this.resetBoard();
    }
    
    public Spot getBox(int x, int y){

        if (x < 0 || x > 7 || y < 0 || y > 7) {
            throw new Exception("Index out of bound");
        }

        return boxes[x][y];
    }
    
    public void resetBoard(){
        
    }
}


class Player{
    public boolean whiteSide;

    public boolean isWhiteSide(){
        return this.whiteSide;
    }
}

class Player1 extends Player {

    public HumanPlayer(boolean whiteSide){
        this.whiteSide = whiteSide;
    }
}

class Player2 extends Player {

    public Player2(boolean whiteSide){
        this.whiteSide = whiteSide;
    }
}

class Move {
    private Player player;
    private Spot start;
    private Spot end;
    private Piece pieceMoved;
    private Piece pieceKilled;

    public Move(Player player, Spot start, Spot end)
    {
        this.player = player;
        this.start = start;
        this.end = end;
        this.pieceMoved = start.getPiece();
    }
}


class Game {
    private Player[] players;
    private Board board;
    private Player currentTurn;
    private GameStatus status;
    private List<Move> movesPlayed;

    private void initialize(Player p1, Player p2){
        players[0] = p1;
        players[1] = p2;

        board.resetBoard();

        if (p1.isWhiteSide()) {
            this.currentTurn = p1;
        }
        else {
            this.currentTurn = p2;
        }

        movesPlayed.clear();
    }

    public boolean isEnd()
    {
        return this.getStatus() != GameStatus.ACTIVE;
    }

    public boolean getStatus()
    {
        return this.status;
    }

    public void setStatus(GameStatus status)
    {
        this.status = status;
    }

    public boolean playerMove(Player player, int startX, 
                                int startY, int endX, int endY)
    {
        Spot startBox = board.getBox(startX, startY);
        Spot endBox = board.getBox(startY, endY);
        Move move = new Move(player, startBox, endBox);
        return this.makeMove(move, player);
    }

    private boolean makeMove(Move move, Player player)
    {
        Piece sourcePiece = move.getStart().getPiece();
        if (sourcePiece == null) {
            return false;
        }

        // valid player
        if (player != currentTurn) {
            return false;
        }

        if (sourcePiece.isWhite() != player.isWhiteSide()) {
            return false;
        }

        // valid move?
        if (!sourcePiece.canMove(board, move.getStart(), 
                                            move.getEnd())) {
            return false;
        }

        // kill?
        Piece destPiece = move.getStart().getPiece();
        if (destPiece != null) {
            destPiece.setKilled(true);
            move.setPieceKilled(destPiece);
        }


        // store the move
        movesPlayed.add(move);

        // move piece from the stat box to end box
        move.getEnd().setPiece(move.getStart().getPiece());
        move.getStart.setPiece(null);

        if (destPiece != null && destPiece instanceof King) {
            if (player.isWhiteSide()) {
                this.setStatus(GameStatus.WHITE_WIN);
            }
            else {
                this.setStatus(GameStatus.BLACK_WIN);
            }
        }

        // set the current turn to the other player
        if (this.currentTurn == players[0]) {
            this.currentTurn = players[1];
        }
        else {
            this.currentTurn = players[0];
        }

        return true;
    }
}
