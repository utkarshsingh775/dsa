import java.util.*;

// 1. Player
class Player {
    String name;
    int position = 0; // 0 = not on board yet

    Player(String name) {
        this.name = name;
    }
}

// 2. Board: size + jumps (snake head -> tail, ladder bottom -> top)
class Board {
    int size;
    Map<Integer, Integer> jumps = new HashMap<>();

    Board(int size) {
        this.size = size;
    }

    void addSnake(int head, int tail) {
        jumps.put(head, tail);
    }

    void addLadder(int bottom, int top) {
        jumps.put(bottom, top);
    }

    int finalPosition(int pos) {
        if (jumps.containsKey(pos)) {
            return jumps.get(pos);
        }
        return pos;
    }
}

// 3. Dice interface: random in real game, fixed in tests
interface Dice {
    int roll();
}

class RandomDice implements Dice {
    Random random = new Random();
    public int roll() {
        return random.nextInt(6) + 1;
    }
}

class FixedDice implements Dice {
    Queue<Integer> rolls = new LinkedList<>();

    FixedDice(int... values) {
        for (int v : values) {
            rolls.add(v);
        }
    }

    public int roll() {
        return rolls.poll();
    }
}

// 4. Game: queue of players, one turn = roll, move, jump, check win
class Game {
    Board board;
    Dice dice;
    Queue<Player> players = new LinkedList<>();
    Player winner = null;

    Game(Board board, Dice dice, List<Player> list) {
        this.board = board;
        this.dice = dice;
        players.addAll(list);
    }

    void playTurn() {
        Player p = players.poll();
        int roll = dice.roll();
        int next = p.position + roll;
        String msg = p.name + " rolls " + roll + ": " + p.position;
        if (next > board.size) {
            msg += " -> stays (needs exact " + (board.size - p.position) + ")";
        } else {
            int afterJump = board.finalPosition(next);
            msg += " -> " + next;
            if (afterJump < next) {
                msg += " -> snake! down to " + afterJump;
            } else if (afterJump > next) {
                msg += " -> ladder! up to " + afterJump;
            }
            p.position = afterJump;
        }
        System.out.println("  " + msg);
        if (p.position == board.size) {
            winner = p;
            return;
        }
        players.add(p); // back of the queue
    }

    Player play() {
        while (winner == null) {
            playTurn();
        }
        return winner;
    }
}

// Demo: input + output (board of 30 so the game is short)
public class SnakeLadderDemo {
    public static void main(String[] args) {
        Board board = new Board(30);
        board.addLadder(3, 22);
        board.addLadder(11, 26);
        board.addSnake(27, 1);
        board.addSnake(21, 9);

        Dice dice = new FixedDice(3, 5, 5, 6, 4, 6, 6, 4);
        Game game = new Game(board, dice, Arrays.asList(new Player("Utkarsh"), new Player("Riya")));
        System.out.println("Board 30 | ladders 3->22, 11->26 | snakes 27->1, 21->9");
        Player w = game.play();
        System.out.println("Winner: " + w.name);
    }
}
