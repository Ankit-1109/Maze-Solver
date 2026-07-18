import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    private static int[][] currentMaze = null;
    private static MazeSolver solver   = null;
    private static boolean solved      = false;

    private static final int[][] DEFAULT_MAZE = {
        {1, 1, 0, 1},
        {1, 1, 1, 1},
        {0, 1, 0, 1},
        {1, 1, 1, 1}
    };

    public static void main(String[] args) {
        printWelcomeBanner();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("  Enter choice: ");

            if (choice == 1) {
                currentMaze = copyMaze(DEFAULT_MAZE);
                solved = false;
                System.out.println();
                System.out.println("  Default 4x4 maze loaded.");
                displayCurrentMaze();
                solveMenu();

            } else if (choice == 2) {
                currentMaze = readCustomMaze();
                if (currentMaze != null) {
                    solved = false;
                    System.out.println("  Custom maze loaded.");
                    displayCurrentMaze();
                    solveMenu();
                }

            } else if (choice == 3) {
                currentMaze = generateRandomMaze();
                if (currentMaze != null) {
                    solved = false;
                    solveMenu();
                }

            } else if (choice == 4) {
                System.out.println();
                System.out.println("  Thank you for using Maze Solver! Goodbye.");
                running = false;

            } else {
                System.out.println("  [!] Invalid choice. Please enter 1-4.");
            }
        }

        sc.close();
    }

    private static void solveMenu() {
        boolean inSolveMenu = true;

        while (inSolveMenu) {
            printSolveMenu();
            int choice = readInt("  Enter choice: ");

            if (choice == 1) {
                ensureSolved();
                if (solver.getSolutionCount() == 0) {
                    System.out.println("  No paths found in this maze.");
                } else {
                    System.out.println();
                    System.out.println("  Printing all " + solver.getSolutionCount() + " solution(s)...");
                    solver.printAllSolutions();
                    solver.printSummary();
                }

            } else if (choice == 2) {
                ensureSolved();
                String sp = solver.getShortestPath();
                if (sp == null) {
                    System.out.println("  No solutions found.");
                } else {
                    System.out.println();
                    System.out.println("  +----------------------------------+");
                    System.out.println("  |  SHORTEST PATH                   |");
                    System.out.println("  +----------------------------------+");
                    System.out.println("  Path   : " + sp);
                    System.out.println("  Length : " + sp.length() + " steps");
                    printSolutionByPath(sp);
                }

            } else if (choice == 3) {
                ensureSolved();
                String lp = solver.getLongestPath();
                if (lp == null) {
                    System.out.println("  No solutions found.");
                } else {
                    System.out.println();
                    System.out.println("  +----------------------------------+");
                    System.out.println("  |  LONGEST PATH                    |");
                    System.out.println("  +----------------------------------+");
                    System.out.println("  Path   : " + lp);
                    System.out.println("  Length : " + lp.length() + " steps");
                    printSolutionByPath(lp);
                }

            } else if (choice == 4) {
                System.out.println();
                System.out.print("  Frame delay in ms (press Enter for default 150ms): ");
                String delayStr = sc.nextLine().trim();
                long delay = 150;
                try {
                    if (!delayStr.isEmpty()) delay = Long.parseLong(delayStr);
                } catch (NumberFormatException e) {
                    System.out.println("  [!] Invalid input, using 150ms.");
                }
                new AnimatedSolver(currentMaze, delay).animate();

            } else if (choice == 5) {
                System.out.println();
                int defaultDepth = Math.min(4, currentMaze.length + currentMaze[0].length - 2);
                System.out.print("  Max tree depth to display (default " + defaultDepth + "): ");
                String depthStr = sc.nextLine().trim();
                int depth = defaultDepth;
                try {
                    if (!depthStr.isEmpty()) depth = Integer.parseInt(depthStr);
                } catch (NumberFormatException e) {
                    System.out.println("  [!] Using default depth.");
                }
                new RecursionTreePrinter(currentMaze, depth).print();

            } else if (choice == 6) {
                System.out.println();
                System.out.print("  Max steps to show (default 80, max recommended 200): ");
                String stepsStr = sc.nextLine().trim();
                int maxSteps = 80;
                try {
                    if (!stepsStr.isEmpty()) maxSteps = Integer.parseInt(stepsStr);
                } catch (NumberFormatException e) {
                    System.out.println("  [!] Using default 80 steps.");
                }
                new DryRun(currentMaze, maxSteps).run();

            } else if (choice == 7) {
                displayCurrentMaze();

            } else if (choice == 8) {
                inSolveMenu = false;

            } else if (choice == 9) {
                System.out.println();
                System.out.println("  Thank you for using Maze Solver! Goodbye.");
                sc.close();
                System.exit(0);

            } else {
                System.out.println("  [!] Invalid choice. Please enter 1-9.");
            }
        }
    }

    /** Runs solve() once per loaded maze; subsequent calls are no-ops. */
    private static void ensureSolved() {
        if (!solved) {
            solver = new MazeSolver(currentMaze);
            System.out.println();
            System.out.println("  Solving maze...");
            long start = System.currentTimeMillis();
            solver.solve();
            long elapsed = System.currentTimeMillis() - start;
            System.out.println("  Done in " + elapsed + " ms.  Found " + solver.getSolutionCount() + " solution(s).");
            solved = true;
        }
    }

    @SuppressWarnings("unchecked")
    private static void printSolutionByPath(String pathStr) {
        for (Object[] sol : solver.getSolutions()) {
            if (pathStr.equals(sol[0])) {
                solver.printCoordinates((List<int[]>) sol[1]);
                solver.printMaze((List<int[]>) sol[1]);
                return;
            }
        }
    }

    private static int[][] readCustomMaze() {
        System.out.println();
        System.out.println("  -- Custom Maze Entry -------------------------------------------");
        System.out.println("  Enter 1 (open) or 0 (wall) values.");
        System.out.println("  Start=(0,0) and End=(rows-1,cols-1) must be 1.");
        System.out.println();

        int rows = readIntInRange("  Number of rows (2-10): ", 2, 10);
        int cols = readIntInRange("  Number of cols (2-10): ", 2, 10);
        int[][] maze = new int[rows][cols];

        System.out.println();
        System.out.println("  Enter each row as space-separated 0s and 1s:");
        System.out.println("  Example (4 cols): 1 0 1 1");
        System.out.println();

        for (int r = 0; r < rows; r++) {
            boolean rowOk = false;
            while (!rowOk) {
                System.out.print("  Row " + r + ": ");
                String[] parts = sc.nextLine().trim().split("\\s+");

                if (parts.length != cols) {
                    System.out.println("  [!] Expected " + cols + " values, got " + parts.length + ". Try again.");
                    continue;
                }

                boolean parseOk = true;
                for (int c = 0; c < cols; c++) {
                    if (!parts[c].equals("0") && !parts[c].equals("1")) {
                        System.out.println("  [!] Only 0 or 1 allowed. Got: " + parts[c]);
                        parseOk = false;
                        break;
                    }
                    maze[r][c] = Integer.parseInt(parts[c]);
                }
                if (parseOk) rowOk = true;
            }
        }

        if (maze[0][0] == 0) {
            System.out.println("  [!] Warning: Start (0,0) was a wall. Changed to 1.");
            maze[0][0] = 1;
        }
        if (maze[rows-1][cols-1] == 0) {
            System.out.println("  [!] Warning: End (" + (rows-1) + "," + (cols-1) + ") was a wall. Changed to 1.");
            maze[rows-1][cols-1] = 1;
        }

        return maze;
    }

    private static int[][] generateRandomMaze() {
        System.out.println();
        System.out.println("  -- Random Maze Generator ---------------------------------------");
        int rows = readIntInRange("  Number of rows (2-10): ", 2, 10);
        int cols = readIntInRange("  Number of cols (2-10): ", 2, 10);
        System.out.println();
        System.out.println("  Density controls extra open cells (0.0=sparse, 1.0=dense).");
        System.out.println("  Higher density = more possible paths.");
        double density = readDouble("  Density (0.0 - 1.0, default 0.5): ", 0.0, 1.0, 0.5);
        MazeGenerator gen = new MazeGenerator(rows, cols, density);
        System.out.println();
        gen.printRawMaze();
        return gen.getMaze();
    }

    private static void displayCurrentMaze() {
        if (currentMaze == null) return;
        int rows = currentMaze.length;
        int cols = currentMaze[0].length;

        System.out.println();
        System.out.println("  Current Maze (" + rows + " x " + cols + ")");
        System.out.println("  1 = Open  |  0 = Wall");
        System.out.println("  Start: (0,0)   End: (" + (rows-1) + "," + (cols-1) + ")");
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
                if (r == 0 && c == 0)               System.out.print("S  ");
                else if (r == rows-1 && c == cols-1) System.out.print("E  ");
                else if (currentMaze[r][c] == 0)    System.out.print("#  ");
                else                                 System.out.print("1  ");
            }
            System.out.println();
        }

        System.out.println();
        System.out.println("  Legend: S=Start  E=End  1=Open  #=Wall");
        System.out.println();
    }

    private static void printWelcomeBanner() {
        System.out.println();
        System.out.println("  +==================================================+");
        System.out.println("  |                                                  |");
        System.out.println("  |    MAZE SOLVER - Recursion & Backtracking        |");
        System.out.println("  |                                                  |");
        System.out.println("  |  Algorithm : DFS + Backtracking                  |");
        System.out.println("  |  Language  : Core Java (Java 8+)                 |");
        System.out.println("  |  Features  : All paths | Shortest | Longest      |");
        System.out.println("  |              Animated  | Dry Run  | Tree View    |");
        System.out.println("  |                                                  |");
        System.out.println("  +==================================================+");
        System.out.println();
    }

    private static void printMainMenu() {
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  |         MAIN MENU               |");
        System.out.println("  +----------------------------------+");
        System.out.println("  |  1. Use Default 4x4 Maze        |");
        System.out.println("  |  2. Enter Custom Maze           |");
        System.out.println("  |  3. Generate Random Maze        |");
        System.out.println("  |  4. Exit                        |");
        System.out.println("  +----------------------------------+");
    }

    private static void printSolveMenu() {
        System.out.println();
        System.out.println("  +------------------------------------------+");
        System.out.println("  |              SOLVE MENU                  |");
        System.out.println("  +------------------------------------------+");
        System.out.println("  |  1. Find All Solutions (paths + mazes)   |");
        System.out.println("  |  2. Show Shortest Path                   |");
        System.out.println("  |  3. Show Longest Path                    |");
        System.out.println("  |  4. Animated Solve (step-by-step)        |");
        System.out.println("  |  5. Recursion Tree (ASCII)               |");
        System.out.println("  |  6. Dry Run (step-by-step trace)         |");
        System.out.println("  |  7. Display Current Maze                 |");
        System.out.println("  |  8. Change Maze (back to main menu)      |");
        System.out.println("  |  9. Exit                                 |");
        System.out.println("  +------------------------------------------+");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  [!] Please enter a valid integer.");
            }
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int val = readInt(prompt);
            if (val >= min && val <= max) return val;
            System.out.println("  [!] Value must be between " + min + " and " + max + ".");
        }
    }

    private static double readDouble(String prompt, double min, double max, double defaultVal) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        if (line.isEmpty()) return defaultVal;
        try {
            double val = Double.parseDouble(line);
            if (val < min || val > max) {
                System.out.println("  [!] Out of range. Using default " + defaultVal);
                return defaultVal;
            }
            return val;
        } catch (NumberFormatException e) {
            System.out.println("  [!] Invalid input. Using default " + defaultVal);
            return defaultVal;
        }
    }

    /** Deep-copies a 2D array so the DEFAULT_MAZE constant is never mutated. */
    private static int[][] copyMaze(int[][] src) {
        int[][] copy = new int[src.length][];
        for (int r = 0; r < src.length; r++) copy[r] = src[r].clone();
        return copy;
    }
}
