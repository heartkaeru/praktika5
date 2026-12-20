package kaeru;

import kaeru.core.Maze;
import kaeru.core.MazeGenerator;
import kaeru.graph.BfsResult;
import kaeru.graph.BreadthFirstSearch;
import kaeru.graph.MazeGraphAdapter;
import kaeru.planning.QLearningAgent;
import kaeru.planning.QLearningResult;
import kaeru.planning.ValueIteration;
import kaeru.planning.ValueIterationResult;

public final class Main {
    private static final long[] SEEDS = {7, 42, 777, 2025, 31415};
    private static final int EPISODES = 2_000;
    private static final int MAX_STEPS = 300;

    private Main() { }

    public static void main(String[] args) {
        System.out.println("seed | BFS path | BFS visited | VI path | VI sweeps | VI updates | Q path | Q success | Q steps");
        System.out.println("-----|----------|-------------|---------|-----------|------------|--------|-----------|--------");
        double bfsLengthSum = 0;
        double viLengthSum = 0;
        double qLengthSum = 0;
        double qSuccessSum = 0;

        for (long seed : SEEDS) {
            Maze maze = MazeGenerator.generate(10, 10, seed);
            MazeGraphAdapter adapter = new MazeGraphAdapter(maze);
            BfsResult bfs = BreadthFirstSearch.findPath(adapter.graph(),
                    adapter.idOf(maze.start()), adapter.idOf(maze.goal()));
            ValueIterationResult vi = new ValueIteration(maze, 0.95, 1e-6, 10_000).solve();
            QLearningAgent agent = new QLearningAgent(maze, maze.states(), maze.start(),
                    0.5, 0.95, 1.0, 0.995, 0.05, seed);
            QLearningResult q = agent.train(EPISODES, MAX_STEPS);

            double successRate = (double) q.successfulEpisodes() / q.episodes();
            System.out.printf(java.util.Locale.ROOT,
                    "%4d | %8d | %11d | %7d | %9d | %10d | %6d | %8.1f%% | %6d%n",
                    seed, bfs.pathLength(), bfs.visitedVertices(), vi.pathLength(), vi.sweeps(),
                    vi.updates(), q.pathLength(), successRate * 100.0, q.totalSteps());
            bfsLengthSum += bfs.pathLength();
            viLengthSum += vi.pathLength();
            qLengthSum += q.pathLength();
            qSuccessSum += successRate;
        }

        System.out.printf(java.util.Locale.ROOT,
                "AVG  | %8.1f |           — | %7.1f |         — |          — | %6.1f | %8.1f%% |      —%n",
                bfsLengthSum / SEEDS.length, viLengthSum / SEEDS.length,
                qLengthSum / SEEDS.length, qSuccessSum * 100.0 / SEEDS.length);
    }
}
