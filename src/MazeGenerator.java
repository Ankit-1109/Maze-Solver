import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Generates a random solvable maze using recursive DFS carving. */
public class MazeGenerator {

    private final int rows;
    private final int cols;
    private final int[][] maze;
    private final boolean[][] genVisited;
    private final Random rand;

    // Direction vectors: Up, Down, Left, Right
    private static final int[] GR = {-1, 1,  0, 0};
    private static final int[] GC = { 0, 0, -1, 1};

    /**
     * @param density  fraction of extra cells opened beyond the DFS tree.
     *                 0.0 = sparse (few paths), 1.0 = dense (many paths)
     */
    public MazeGenerator(int rows, int cols, double density) {
        this.rows       = rows;
        this.cols       = cols;
        this.maze       = new int[rows][cols];
        this.genVisited = new boolean[rows][cols];
        this.rand       = new Random();
        generateMaze(density);
    }

    private void generateMaze(double density) {
        carveMaze(0, 0);

        // Randomly open extra cells to create multiple solution paths
        int extras = (int)((rows * cols) * density * 0.3);
        for (int i = 0; i < extras; i++) {
            maze[rand.nextInt(rows)][rand.nextInt(cols)] = 1;
        }

        maze[0][0]           = 1;
        maze[rows-1][cols-1] = 1;
    }

    private void carveMaze(int r, int c) {
        maze[r][c]       = 1;
        genVisited[r][c] = true;

        List<Integer> dirs = new ArrayList<Integer>();
        dirs.add(0); dirs.add(1); dirs.add(2); dirs.add(3);
        Collections.shuffle(dirs, rand);

        for (int d : dirs) {
            int nr = r + GR[d];
            int nc = c + GC[d];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && !genVisited[nr][nc]) {
                carveMaze(nr, nc);
            }
        }
    }

    public int[][] getMaze() { return maze; }

    public void printRawMaze() {
        System.out.println("  Generated Maze (1=open, 0=wall):");
        System.out.println();
        System.out.print("      ");
        for (int c = 0; c < cols; c++) System.out.printf("%-3d", c);
        System.out.println();
        System.out.print("      ");
        for (int c = 0; c < cols; c++) System.out.print("---");
        System.out.println();
        for (int r = 0; r < rows; r++) {
            System.out.printf("  %2d|  ", r);
            for (int c = 0; c < cols; c++) System.out.print(maze[r][c] + "  ");
            System.out.println();
        }
        System.out.println();
    }
}
