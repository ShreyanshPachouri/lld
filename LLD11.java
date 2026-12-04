import java.util.*;

class Symbol{
    char mark;

    public Symbol(char mark){
        this.mark = mark;
    }
}

class Board{
    Symbol[][] grid;
    int size;
    Symbol emptySymbol;

    public Board(int size){
        this.size = size;
        this.grid = new Symbol[this.size][this.size];
        this.emptySymbol = new Symbol('$');

        for(int row = 0; row < this.size; row ++){
            for(int column = 0; column < this.size; column ++){
                grid[row][column] = this.emptySymbol;
            }
        }
    }

    public boolean isCellEmpty(int row, int column){
        if(row >= this.size || column >= this.size || row < 0 || column < 0){
            System.out.println("Cell is out of bounds");
            return false;
        }

        return this.grid[row][column] == this.emptySymbol;
    }

    public void placeMark(int row, int column, Symbol symbol){
        if(row >= this.size || column >= this.size || row < 0 || column < 0){
            System.out.println("Cell is out of bounds");
            return;
        }

        this.grid[row][column] = symbol;
    }

    public void display(){
        for(Symbol[] row: this.grid){
            for(Symbol symbol: row){
                System.out.println(symbol.mark);
            }
        }
    }
}

class Player{
    static int nextID = 1;
    int id;
    String name;
    Symbol symbol;
    int score;

    public Player(String name, Symbol symbol){
        this.id = nextID ++;
        this.name = name;
        this.score = 0;
        this.symbol = symbol;
    }
}

enum GameType{
    STANDARD;
}

abstract class RuleStrategy{
    public abstract boolean isValidMove(Board board, int row, int column);
    public abstract boolean checkWin(Board board, Symbol symbol);
    public abstract boolean checkDraw(Board board);
}

class StandardRules extends RuleStrategy{
    public boolean isValidMove(Board board, int row, int column){
        return board.isCellEmpty(row, column);
    }

    public boolean checkWin(Board board, Symbol symbol){
        for(int row = 0; row < board.size; row ++){
            boolean winning = true;

            for(int column = 0; column < board.size; column ++){
                if(board.grid[row][column] != symbol){
                    winning = false;
                    break;
                }
            }

            if(winning){
                return true;
            }
        }

        for(int column = 0; column < board.size; column ++){
            boolean winning = true;

            for(int row = 0; row < board.size; row ++){
                if(board.grid[row][column] != symbol){
                    winning = false;
                    break;
                }
            }

            if(winning){
                return true;
            }
        }

        boolean diagonalWin = true;

        for(int row = 0, column = 0; row < board.size && column < board.size; row ++, column ++){
            if(board.grid[row][column] != symbol){
                diagonalWin = false;
            }
        }

        if(diagonalWin){
            return true;
        }

        diagonalWin = true;

        for(int row = 0, column = board.size - 1; row < board.size && column >= 0; row ++, column --){
            if(board.grid[row][column] != symbol){
                diagonalWin = false;
            }
        }

        return diagonalWin;
    }

    public boolean checkDraw(Board board){
        for(int row = 0; row < board.size; row ++){
            for(int column = 0; column < board.size; column ++){
                if(board.grid[row][column] == board.emptySymbol){
                    return false;
                }
            }
        }

        return true;
    }
}

abstract class IObserver{
    public abstract void update(String message);
}

class ConsoleNotifier extends IObserver{
    public void update(String message){
        System.out.println(message);
    }
}

class Game{
    Board board;
    Deque<Player> players;
    RuleStrategy ruleStrategy;
    ArrayList<IObserver> observers;
    boolean isGameOver; 
    Scanner sc = new Scanner(System.in);

    public Game(int size, RuleStrategy ruleStrategy){
        this.board = new Board(size);
        this.players = new ArrayDeque<>();
        this.ruleStrategy = ruleStrategy;
        this.observers = new ArrayList<>();
        this.isGameOver = false;
    }

    public void addPlayer(Player player){
        this.players.addLast(player);
    }

    public void addObserver(IObserver observer){
        this.observers.add(observer);
    }

    public void notify(String message){
        for(IObserver observer: this.observers){
            observer.update(message);
        }
    }

    public void play(){
        while(!this.isGameOver){
            this.board.display();

            Player currentPlayer = this.players.pollFirst();
            char currentPlayerMark = currentPlayer.symbol.mark;
            notify("Current turn: " + currentPlayer.name + " with mark " + currentPlayerMark);

            System.out.print(currentPlayer.name + ", enter the row and column where you will place your mark");
            int row = sc.nextInt();
            int column = sc.nextInt();

            boolean isCellEmpty = this.ruleStrategy.isValidMove(board, row, column);

            while(!isCellEmpty){
                System.out.println("Cell is already occupied or out of bounds. Try new row and column.");
                row = sc.nextInt();
                column = sc.nextInt();
                isCellEmpty = this.ruleStrategy.isValidMove(board, row, column);
            }

            board.placeMark(row, column, currentPlayer.symbol);
            notify(currentPlayer.name + " has placed " + currentPlayerMark + " on cell(" + row + ", " + column + ")");

            boolean hasWon = this.ruleStrategy.checkWin(board, currentPlayer.symbol);

            if(hasWon){
                notify(currentPlayer + " with mark " + currentPlayerMark + " has won the game.");
                currentPlayer.score += 3;
                isGameOver = true;
                break;
            }

            boolean isDrawn = this.ruleStrategy.checkDraw(board);

            if(isDrawn){
                notify("Match is drawn");
                isGameOver = true;
                currentPlayer.score ++;

                while(players.size() > 0){
                    Player player = players.pollFirst();
                    player.score ++;
                }
            }

            players.addLast(currentPlayer);
        }
    }
}

class GameFactory{
    private static GameFactory instance;
    Game game;
    GameType gameType;

    private GameFactory(){};

    public static synchronized GameFactory getInstance(){
        if(instance == null){
            instance = new GameFactory();
        }

        return instance;
    }

    public Game createGame(GameType gameType, int size){
        if(gameType.equals(GameType.STANDARD)){
            return new Game(size, new StandardRules());
        }

        return null;
    }
}