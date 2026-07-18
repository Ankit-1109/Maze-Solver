/**
 * Animates the DFS backtracking process step by step in the console.
 * Only finds the first solution; stops once it is reached.
 *
 * ANSI codes used:
 *   \033[H\033[2J  — clear screen
 *   \033[1;32m     — bold green  (@, current cell)
 *   \033[1;33m     — bold yellow (~, cells on current path)
 *   \033[0m        — reset color
 */
public class AnimatedSolver {

    private final int[][] maze;
    private final int rows;
    private final int cols;
    private final boolean[][] visited;
    private final boolean[][] onCurrentPath;
    private final long delayMs;
    private boolean foundOne = false;

    private static final int[]  DR = { 1,  0,  0, -1 };
    private static final int[]  DC = { 0,  1, -1,  0 };
    private static final char[] DM = {'D','R','L','U'};

    public AnimatedSolver(int[][] maze, long delayMs) {
        this.maze          = maze;
        this.rows          = maze.length;
        this.cols          = maze[0].length;
        this.visited       = new boolean[rows][cols];
        this.onCurrentPath = new boolean[rows][cols];
        this.delayMs       = delayMs;
    }

    public void animate() {
        System.out.println("  Starting animated solve (first path only)...");
        delay(800);
        animateSolve(0, 0, new StringBuilder());
        if (!foundOne) System.out.println("  No solution found.");
    }

    private void animateSolve(int row, int col, StringBuilder path) {
        if (foundOne) return;

        visited[row][col]       = true;
        onCurrentPath[row][col] = true;
        renderFrame(row, col, path.toString());
        delay(delayMs);

        if (row == rows - 1 && col == cols - 1) {
            foundOne = true;
            clearScreen();
            System.out.println();
            System.out.println("  SOLUTION FOUND!");
            System.out.println("  Path: " + path.toString());
            System.out.println("  Length: " + path.length() + " moves");
            System.out.println();
            renderColorMaze(onCurrentPath);
            return;
        }

        for (int d = 0; d < 4; d++) {
            if (foundOne) break;
            int nr = row + DR[d];
            int nc = col + DC[d];
            if (!isSafe(nr, nc)) continue;
            path.append(DM[d]);
            animateSolve(nr, nc, path);
            if (!foundOne) path.deleteCharAt(path.length() - 1);
        }

        if (!foundOne) {
            visited[row][col]       = false;
            onCurrentPath[row][col] = false;
        }
    }

    private void renderFrame(int curR, int curC, String path) {
        clearScreen();
        System.out.println();
        System.out.println("  ==========================================");
        System.out.println("   MAZE SOLVER  -  Animated DFS");
        System.out.println("  ==========================================");
        System.out.println("   Path so far : " + path);
        System.out.println("   Steps taken : " + path.length());
        System.out.println("   Target      : (" + (rows-1) + "," + (cols-1) + ")");
        System.out.println();

        System.out.print("      ");
        for (int c = 0; c < cols; c++) System.out.printf("%-3d", c);
        System.out.println();
        System.out.print("      ");
        for (int c = 0; c < cols; c++) System.out.print("---");
        System.out.println();

        for (int r = 0; r < rows; r++) {
            System.out.printf("  %2d|  ", r);
            for (int c = 0; c < cols; c++) {
                if (r == curR && c == curC)  System.out.print("\033[1;32m@\033[0m  ");
                else if (onCurrentPath[r][c]) System.out.print("\033[1;33m~\033[0m  ");
                else if (maze[r][c] == 0)     System.out.print("#  ");
                else                          System.out.print(".  ");
            }
            System.out.println();
        }
        System.out.println();
        System.out.println("   Legend: @=Current  ~=Path  .=Open  #=Wall");
    }

    private void renderColorMaze(boolean[][] pathMask) {
        System.out.print("      ");
        for (int c = 0; c < cols; c++) System.out.printf("%-3d", c);
        System.out.println();
        System.out.print("      ");
        for (int c = 0; c < cols; c++) System.out.print("---");
        System.out.println();

        for (int r = 0; r < rows; r++) {
            System.out.printf("  %2d|  ", r);
            for (int c = 0; c < cols; c++) {
                if (pathMask[r][c])     System.out.print("\033[1;32m*\033[0m  ");
                else if (maze[r][c]==0) System.out.print("#  ");
                else                    System.out.print(".  ");
            }
            System.out.println();
        }
    }

    private boolean isSafe(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols
            && maze[r][c] == 1 && !visited[r][c];
    }

    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private void delay(long ms) {
        try { Thread.sleep(ms); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
