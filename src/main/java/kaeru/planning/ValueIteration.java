package kaeru.planning;

import kaeru.core.Action;
import kaeru.core.Maze;
import kaeru.core.Position;
import kaeru.core.Transition;


public final class ValueIteration {
    private final Maze maze;
    private final double gamma;
    private final double tolerance;
    private final int maxSweeps;

    public ValueIteration(Maze maze, double gamma, double tolerance, int maxSweeps) {
        if (maze == null) throw new IllegalArgumentException("Лабиринт не должен быть null");
        if (gamma < 0.0 || gamma >= 1.0) {
            throw new IllegalArgumentException("gamma должен быть в диапазоне [0, 1)");
        }
        if (tolerance <= 0.0) throw new IllegalArgumentException("Порог сходимости должен быть положительным");
        if (maxSweeps <= 0) throw new IllegalArgumentException("Число проходов должно быть положительным");
        this.maze = maze;
        this.gamma = gamma;
        this.tolerance = tolerance;
        this.maxSweeps = maxSweeps;
    }

    
    public ValueIterationResult solve() {
        int stateCount = maze.stateCount();
        int goalId = maze.idOf(maze.goal());
        double[] values = new double[stateCount];
        double[] nextValues = new double[stateCount];
        long updates = 0;
        int sweeps = 0;
        boolean converged = false;

        while (sweeps < maxSweeps) {
            double delta = 0.0;
            sweeps++;

            for (int stateId = 0; stateId < stateCount; stateId++) {
                if (stateId == goalId) {
                    nextValues[stateId] = 0.0;
                    continue;
                }

                Position state = maze.stateAt(stateId);
                double bestValue = Double.NEGATIVE_INFINITY;
                for (Action action : Action.values()) {
                    Transition transition = maze.step(state, action);
                    int nextId = maze.idOf(transition.nextState());
                    double futureValue = transition.terminal() ? 0.0 : values[nextId];
                    double candidate = transition.reward() + gamma * futureValue;
                    bestValue = Math.max(bestValue, candidate);
                }

                nextValues[stateId] = bestValue;
                delta = Math.max(delta, Math.abs(bestValue - values[stateId]));
                updates++;
            }
            double[] previousValues = values;
            values = nextValues;
            nextValues = previousValues;

            if (delta < tolerance) {
                converged = true;
                break;
            }
        }
        Action[] policy = buildGreedyPolicy(values, goalId);
        Position[] path = followPolicy(policy, goalId);
        return new ValueIterationResult(values, policy, path, sweeps, updates, converged);
    }

    
    private Action[] buildGreedyPolicy(double[] values, int goalId) {
        Action[] policy = new Action[values.length];
        for (int stateId = 0; stateId < values.length; stateId++) {
            if (stateId == goalId) continue;

            Position state = maze.stateAt(stateId);
            double bestValue = Double.NEGATIVE_INFINITY;
            for (Action action : Action.values()) {
                Transition transition = maze.step(state, action);
                int nextId = maze.idOf(transition.nextState());
                double futureValue = transition.terminal() ? 0.0 : values[nextId];
                double candidate = transition.reward() + gamma * futureValue;
                if (candidate > bestValue) {
                    bestValue = candidate;
                    policy[stateId] = action;
                }
            }
        }
        return policy;
    }

    
    private Position[] followPolicy(Action[] policy, int goalId) {
        Position[] path = new Position[maze.stateCount() + 1];
        boolean[] seen = new boolean[maze.stateCount()];
        int stateId = maze.idOf(maze.start());
        int length = 0;

        while (length < path.length) {
            if (seen[stateId]) return new Position[0];
            seen[stateId] = true;
            path[length++] = maze.stateAt(stateId);
            if (stateId == goalId) {
                Position[] result = new Position[length];
                System.arraycopy(path, 0, result, 0, length);
                return result;
            }

            Action action = policy[stateId];
            if (action == null) return new Position[0];
            Transition transition = maze.step(maze.stateAt(stateId), action);
            stateId = maze.idOf(transition.nextState());
        }
        return new Position[0];
    }
}
