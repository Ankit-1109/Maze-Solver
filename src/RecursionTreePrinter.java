/**
 * Prints an ASCII representation of the DFS recursion tree.
 * Tree depth is capped at maxDepth to avoid flooding the console.
 */
public class RecursionTreePrinter {

    private final int[][] maze;
    private final int rows;
    private final int cols;
    private final boolean[][] visited;
    private final int maxDepth;
    private int nodeCount = 0;

    private static final int[]  DR = { 1,  0,  0, -1 };
    private static final int[]  DC = { 0,  1, -1,  0 };
    private static final char[] DM = {'D','R','L','U'};

    public RecursionTreePrinter(int[][] maze, int maxDepth) {
        this.maze     = maze;
        this.rows     = maze.length;
        this.cols     = maze[0].length;
        this.visited  = new boolean[rows][cols];
        this.maxDepth = maxDepth;
    }

    public void print() {
        System.out.println();
        System.out.println("  RECURSION TREE (depth limit: " + maxDepth + ")");
        System.out.println("  -----------------------------------------");
        System.out.println("  solve(0,0) path=\"\"");

        visited[0][0] = true;
        printTree(0, 0, "", "", 0);
        visited[0][0] = false;

        System.out.println();
        System.out.println("  Total nodes explored: " + nodeCount);
    }

    private void printTree(int row, int col, String path, String indent, int depth) {
        if (depth >= maxDepth) {
            System.out.println(indent + "  ... [depth limit reached]");
            return;
        }

        String[] lines  = new String[4];
        boolean[] canGo = new boolean[4];

        for (int d = 0; d < 4; d++) {
            int nr = row + DR[d];
            int nc = col + DC[d];
            canGo[d] = true;

            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                lines[d] = "" + DM[d] + " -> [OUT OF BOUNDS]";
                canGo[d] = false;
            } else if (maze[nr][nc] == 0) {
                lines[d] = "" + DM[d] + " -> [WALL at (" + nr + "," + nc + ")]";
                canGo[d] = false;
            } else if (visited[nr][nc]) {
                lines[d] = "" + DM[d] + " -> [VISITED (" + nr + "," + nc + ")]";
                canGo[d] = false;
            } else {
                String nextPath = path + DM[d];
                if (nr == rows - 1 && nc == cols - 1) {
                    lines[d] = "" + DM[d] + " -> solve(" + nr + "," + nc + ") path=\"" + nextPath + "\"  ** SOLUTION **";
                } else {
                    lines[d] = "" + DM[d] + " -> solve(" + nr + "," + nc + ") path=\"" + nextPath + "\"";
                }
            }
        }

        for (int d = 0; d < 4; d++) {
            // Last direction uses a closing branch; others keep a vertical bar for children
            String childIndent = (d == 3) ? indent + "      " : indent + "  |   ";

            System.out.println(indent + "  +-- " + lines[d]);
            nodeCount++;

            if (canGo[d]) {
                int nr = row + DR[d];
                int nc = col + DC[d];
                // Destination is a leaf — don't recurse into it
                if (!(nr == rows - 1 && nc == cols - 1)) {
                    visited[nr][nc] = true;
                    printTree(nr, nc, path + DM[d], childIndent, depth + 1);
                    visited[nr][nc] = false;
                }
            }
        }
    }
}
