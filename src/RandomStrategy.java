import java.util.Random;

public class RandomStrategy implements Strategy {
    private Random rand = new Random();

    @Override
    public String getMove(String playerMove) {
        int num = rand.nextInt(3);
        if (num == 0) return "R";
        else if (num == 1) return "P";
        else return "S";
    }
}
