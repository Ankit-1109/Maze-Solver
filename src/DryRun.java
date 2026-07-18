import java.util.ArrayList;
import java.util.List;

/**
 * Prints an annotated, step-by-step trace of the DFS backtracking algorithm,
 * including the state of visited[][] after every mark/unmark.
 */
public class DryRun {

    private final int[][] maze;
    private final int rows;
    private final int cols;
    private final boolean[][] visited;

    private int stepNumber    = 0;
    private int solutionCount = 0;
    private final int maxSteps;

    private static final int[]  DR = { 1,  0,  0, -1 };
    private static final int[]  DC = { 0,  1, -1,  0 };
    private static final char[] DM = {'D','R','L','U'};

    public DryRun(int[][] maze, int maxSteps) {
        this.maze     = maze;
        this.rows     = maze.length;
        this.cols     = maze[0].length;
        this.visited  = new boolean[rows][cols];
        this.maxSteps = maxSteps;
    }

    public void run() {
        System.out.println();
        System.out.println("  +----------------------------------------------------+");
        System.out.println("  |               DRY RUN - STEP BY STEP               |");
        System.out.println("  +----------------------------------------------------+");
        System.out.println();
        System.out.println("  Maze Size  : " + rows + " x " + cols);
        System.out.println("  Start      : (0, 0)");
        System.out.println("  Destination: (" + (rows-1) + ", " + (cols-1) + ")");
        System.out.println("  Directions : D=Down R=Right L=Left U=Up");
        System.out.println();
        System.out.println("  -----------------------------------------------------");

        dryRunSolve(0, 0, new StringBuilder(), 0);

        System.out.println();
        System.out.println("  -----------------------------------------------------");
        System.out.println("  DRY RUN COMPLETE");
        System.out.println("  Total Steps    : " + stepNumber);
        System.out.println("  Total Solutions: " + solutionCount);
        if (stepNumber >= maxSteps) {
            System.out.println("  [Note: Output was capped at " + maxSteps + " steps]");
        }
    }

    private void dryRunSolve(int row, int col, StringBuilder path, int depth) {
        if (stepNumber >= maxSteps) return;

        String indent = buildIndent(depth);

        printStep(++stepNumber, indent, "ENTER  (" + row + "," + col + ")  path=\"" + path + "\"");

        visited[row][col] = true;
        printStep(++stepNumber, indent, "MARK   visited[" + row + "][" + col + "] = true");
        printVisited(indent);

        if (row == rows - 1 && col == cols - 1) {
            solutionCount++;
            printStep(++stepNumber, indent,
                ">>> DESTINATION REACHED! Solution #" + solutionCount + "  path=\"" + path + "\"");
            visited[row][col] = false;
            printStep(++stepNumber, indent,
                "UNMARK visited[" + row + "][" + col + "] = false  <- BACKTRACK");
            return;
        }

        for (int d = 0; d < 4 && stepNumber < maxSteps; d++) {
            int nr = row + DR[d];
            int nc = col + DC[d];
            printStep(++stepNumber, indent, "TRY    " + DM[d] + " -> (" + nr + "," + nc + ")");

            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                printStep(++stepNumber, indent, "SKIP   OUT OF BOUNDS");
                continue;
            }
            if (maze[nr][nc] == 0) {
                printStep(++stepNumber, indent, "SKIP   WALL at (" + nr + "," + nc + ")");
                continue;
            }
            if (visited[nr][nc]) {
                printStep(++stepNumber, indent, "SKIP   ALREADY VISITED (" + nr + "," + nc + ")");
                continue;
            }

            path.append(DM[d]);
            printStep(++stepNumber, indent,
                "MOVE   " + DM[d] + " -> (" + nr + "," + nc + ")  path now=\"" + path + "\"");

            dryRunSolve(nr, nc, path, depth + 1);

            if (stepNumber < maxSteps) {
                path.deleteCharAt(path.length() - 1);
                printStep(++stepNumber, indent,
                    "BACK   removed '" + DM[d] + "'  path now=\"" + path + "\"  <- BACKTRACK");
            }
        }

        visited[row][col] = false;
        if (stepNumber < maxSteps) {
            printStep(++stepNumber, indent,
                "UNMARK visited[" + row + "][" + col + "] = false  <- BACKTRACK");
        }
    }

    private void printStep(int n, String indent, String msg) {
        System.out.printf("  [Step %3d]%s %s%n", n, indent, msg);
    }

    private void printVisited(String indent) {
        System.out.println(indent + "           visited[][]:");
        for (int r = 0; r < rows; r++) {
            System.out.print(indent + "             ");
            for (int c = 0; c < cols; c++) System.out.print(visited[r][c] ? "T " : "F ");
            System.out.println();
        }
    }

    private String buildIndent(int depth) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < depth; i++) sb.append("  ");
        return sb.toString();
    }
}
