import java.util.ArrayList;
import java.util.List;

/**
 * Solves a maze using DFS + backtracking.
 * Finds every valid path from (0,0) to (rows-1, cols-1).
 *
 * Time  : O(4^(N*M)) — up to 4 directions tried at each cell
 * Space : O(N*M)     — visited array + recursion stack depth
 */
public class MazeSolver {

    private final int[][] maze;
    private final int rows;
    private final int cols;
    private final boolean[][] visited;

    // Each element: Object[]{ String path, List<int[]> coords }
    private final List<Object[]> solutions = new ArrayList<Object[]>();
    private int solutionCount = 0;

    // Direction order: Down, Right, Left, Up
    private static final int[]  DR = { 1,  0,  0, -1 };
    private static final int[]  DC = { 0,  1, -1,  0 };
    private static final char[] DM = {'D','R','L','U'};

    private String shortestPath = null;
    private String longestPath  = null;

    public MazeSolver(int[][] maze) {
        this.maze    = maze;
        this.rows    = maze.length;
        this.cols    = maze[0].length;
        this.visited = new boolean[rows][cols];
    }

    /** Starts DFS from (0,0). Results available via getters after this returns. */
    public void solve() {
        solutions.clear();
        solutionCount = 0;
        shortestPath  = null;
        longestPath   = null;

        if (maze[0][0] == 0 || maze[rows - 1][cols - 1] == 0) {
            System.out.println("  [!] Start or destination cell is blocked. No solution possible.");
            return;
        }

        solveMaze(0, 0, new StringBuilder(), new ArrayList<int[]>());
    }

    private void solveMaze(int row, int col, StringBuilder path, List<int[]> coords) {
        visited[row][col] = true;
        coords.add(new int[]{row, col});

        if (row == rows - 1 && col == cols - 1) {
            solutionCount++;
            String pathStr = path.toString();

            // Deep-copy coords so the stored list isn't mutated by future backtracking
            List<int[]> coordCopy = new ArrayList<int[]>(coords);
            solutions.add(new Object[]{pathStr, coordCopy});

            if (shortestPath == null || pathStr.length() < shortestPath.length()) shortestPath = pathStr;
            if (longestPath  == null || pathStr.length() > longestPath.length())  longestPath  = pathStr;

            visited[row][col] = false;
            coords.remove(coords.size() - 1);
            return;
        }

        for (int d = 0; d < 4; d++) {
            int nr = row + DR[d];
            int nc = col + DC[d];

            if (!isSafe(nr, nc)) continue;

            path.append(DM[d]);
            solveMaze(nr, nc, path, coords);
            path.deleteCharAt(path.length() - 1); // backtrack
        }

        visited[row][col] = false;
        coords.remove(coords.size() - 1);
    }

    /** Returns true if (row, col) is in bounds, not a wall, and not yet visited. */
    public boolean isSafe(int row, int col) {
        if (row < 0 || row >= rows) return false;
        if (col < 0 || col >= cols) return false;
        if (maze[row][col] == 0)    return false;
        if (visited[row][col])      return false;
        return true;
    }

    @SuppressWarnings("unchecked")
    public void printAllSolutions() {
        if (solutions.isEmpty()) {
            System.out.println("  No solutions found.");
            return;
        }

        for (int i = 0; i < solutions.size(); i++) {
            Object[]    sol       = solutions.get(i);
            String      pathStr   = (String)      sol[0];
            List<int[]> coordList = (List<int[]>) sol[1];

            System.out.println();
            System.out.println("  +-------------------------------------+");
            System.out.println("  |  Solution " + padRight(String.valueOf(i + 1), 26) + "|");
            System.out.println("  +-------------------------------------+");

            printPath(pathStr);
            printCoordinates(coordList);
            printMaze(coordList);
            System.out.println();
        }
    }

    public void printPath(String pathStr) {
        System.out.println();
        System.out.println("  Path:");
        System.out.print("    ");
        for (int i = 0; i < pathStr.length(); i++) {
            System.out.print(pathStr.charAt(i) + " ");
        }
        System.out.println();
        System.out.println("    (compact: " + pathStr + ")");
        System.out.println("    Length  : " + pathStr.length() + " moves");
    }

    public void printCoordinates(List<int[]> coordList) {
        System.out.println();
        System.out.println("  Coordinates:");
        for (int[] cell : coordList) {
            System.out.println("    (" + cell[0] + "," + cell[1] + ")");
        }
    }

    public void printMaze(List<int[]> coordList) {
        System.out.println();
        System.out.println("  Maze (path marked with '*'):");
        System.out.println();

        boolean[][] onPath = new boolean[rows][cols];
        for (int[] cell : coordList) {
            onPath[cell[0]][cell[1]] = true;
        }

        System.out.print("      ");
        for (int c = 0; c < cols; c++) System.out.printf("%-3d", c);
        System.out.println();
        System.out.print("      ");
        for (int c = 0; c < cols; c++) System.out.print("---");
        System.out.println();

        for (int r = 0; r < rows; r++) {
            System.out.printf("  %2d|  ", r);
            for (int c = 0; c < cols; c++) {
                if (onPath[r][c])       System.out.print("*  ");
                else if (maze[r][c]==0) System.out.print("#  ");
                else                    System.out.print(".  ");
            }
            System.out.println();
        }
        System.out.println();
        System.out.println("  Legend: * = Path  # = Wall  . = Open (unused)");
    }

    public void printSummary() {
        System.out.println();
        System.out.println("  +======================================+");
        System.out.println("  |           SUMMARY                    |");
        System.out.println("  +======================================+");
        System.out.printf ("  |  Total Solutions Found : %-13d|%n", solutionCount);
        if (shortestPath != null) {
            System.out.printf("  |  Shortest Path Length  : %-13d|%n", shortestPath.length());
            System.out.printf("  |  Shortest Path         : %-13s|%n", shortestPath);
        }
        if (longestPath != null) {
            System.out.printf("  |  Longest Path Length   : %-13d|%n", longestPath.length());
            System.out.printf("  |  Longest Path          : %-13s|%n", longestPath);
        }
        System.out.println("  +======================================+");
    }

    private static String padRight(String s, int width) {
        while (s.length() < width) s = s + " ";
        return s;
    }

    public int getSolutionCount()        { return solutionCount; }
    public String getShortestPath()      { return shortestPath;  }
    public String getLongestPath()       { return longestPath;   }
    public List<Object[]> getSolutions() { return solutions;     }
    public int getRows()                 { return rows;          }
    public int getCols()                 { return cols;          }
    public int[][] getMaze()             { return maze;          }
}
