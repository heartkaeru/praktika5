package kaeru.planning;

import kaeru.core.Action;
import kaeru.core.Environment;
import kaeru.core.Position;
import kaeru.core.Transition;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;


public final class QLearningAgent {
    
    private static final Action[] ACTIONS = Action.values();

    
    private final Environment environment;
    
    private final Position[] states;
    
    private final Position start;
    
    private final Map<Position, Integer> stateIds;
    
    private final double alpha;
    
    private final double gamma;
    
    private final double epsilonDecay;
    
    private final double minEpsilon;
    
    private final Random random;
    
    private final double[][] qValues;
    
    private final int[][] visits;
    
    private double epsilon;

    
    public QLearningAgent(Environment environment, Position[] states, Position start,
                         double alpha, double gamma, double epsilon,
                         double epsilonDecay, double minEpsilon, long seed) {
        if (environment == null) throw new IllegalArgumentException("Среда не должна быть null");
        if (states == null || states.length == 0) {
            throw new IllegalArgumentException("Нужен непустой список состояний");
        }
        if (start == null) throw new IllegalArgumentException("Начальное состояние не должно быть null");
        requireRange("alpha", alpha, 0.0, 1.0);
        requireRange("gamma", gamma, 0.0, 1.0);
        requireRange("epsilon", epsilon, 0.0, 1.0);
        requireRange("epsilonDecay", epsilonDecay, 0.0, 1.0);
        requireRange("minEpsilon", minEpsilon, 0.0, 1.0);
        if (minEpsilon > epsilon) {
            throw new IllegalArgumentException("minEpsilon не может быть больше начального epsilon");
        }

        this.environment = environment;
        this.states = states.clone();
        this.start = start;
        this.alpha = alpha;
        this.gamma = gamma;
        this.epsilon = epsilon;
        this.epsilonDecay = epsilonDecay;
        this.minEpsilon = minEpsilon;
        this.random = new Random(seed);
        this.stateIds = new HashMap<>();
        for (int id = 0; id < this.states.length; id++) {
            Position state = this.states[id];
            if (state == null) throw new IllegalArgumentException("Состояние не должно быть null");
            if (stateIds.put(state, id) != null) {
                throw new IllegalArgumentException("Список содержит повторяющиеся состояния: " + state);
            }
        }
        if (!stateIds.containsKey(start)) {
            throw new IllegalArgumentException("Начального состояния нет в списке состояний");
        }
        this.qValues = new double[states.length][ACTIONS.length];
        this.visits = new int[states.length][ACTIONS.length];
    }

    
    public QLearningResult train(int episodes, int maxStepsPerEpisode) {
        if (episodes <= 0) throw new IllegalArgumentException("Число эпизодов должно быть положительным");
        if (maxStepsPerEpisode <= 0) {
            throw new IllegalArgumentException("Лимит шагов эпизода должен быть положительным");
        }

        double[] episodeReturns = new double[episodes];
        int successfulEpisodes = 0;
        long totalSteps = 0;

        for (int episode = 0; episode < episodes; episode++) {
            Position state = start;
            double episodeReturn = 0.0;
            for (int step = 0; step < maxStepsPerEpisode && !environment.isTerminal(state); step++) {
                int stateId = idOf(state);
                int actionId = chooseAction(stateId);
                Transition transition = environment.step(state, ACTIONS[actionId]);
                if (transition == null || transition.nextState() == null) {
                    throw new IllegalStateException("Среда вернула пустой переход");
                }
                int nextId = idOf(transition.nextState());
                double futureValue = transition.terminal() ? 0.0 : max(qValues[nextId]);
                double target = transition.reward() + gamma * futureValue;
                qValues[stateId][actionId] += alpha * (target - qValues[stateId][actionId]);
                visits[stateId][actionId]++;
                episodeReturn += transition.reward();
                totalSteps++;
                state = transition.nextState();

                if (transition.terminal()) {
                    successfulEpisodes++;
                    break;
                }
            }
            episodeReturns[episode] = episodeReturn;
            epsilon = Math.max(minEpsilon, epsilon * epsilonDecay);
        }

        return new QLearningResult(qValues, visits, episodeReturns, successfulEpisodes,
                totalSteps, greedyPath());
    }

    
    public double epsilon() {
        return epsilon;
    }

    
    private int chooseAction(int stateId) {
        if (random.nextDouble() < epsilon) return random.nextInt(ACTIONS.length);
        double bestValue = max(qValues[stateId]);
        int[] ties = new int[ACTIONS.length];
        int tieCount = 0;
        for (int action = 0; action < ACTIONS.length; action++) {
            if (Double.compare(qValues[stateId][action], bestValue) == 0) {
                ties[tieCount++] = action;
            }
        }
        return ties[random.nextInt(tieCount)];
    }

    
    private Position[] greedyPath() {
        Position[] path = new Position[states.length + 1];
        Set<Position> seen = new HashSet<>();
        Position state = start;
        int length = 0;

        while (!environment.isTerminal(state) && length < path.length) {
            if (!seen.add(state)) return new Position[0];
            path[length++] = state;
            int actionId = bestAction(idOf(state));
            Transition transition = environment.step(state, ACTIONS[actionId]);
            if (transition == null || transition.nextState() == null) return new Position[0];
            state = transition.nextState();
        }
        if (!environment.isTerminal(state)) return new Position[0];
        path[length++] = state;
        Position[] result = new Position[length];
        System.arraycopy(path, 0, result, 0, length);
        return result;
    }

    
    private int bestAction(int stateId) {
        double bestValue = max(qValues[stateId]);
        for (int action = 0; action < ACTIONS.length; action++) {
            if (Double.compare(qValues[stateId][action], bestValue) == 0) return action;
        }
        throw new IllegalStateException("Не удалось выбрать действие");
    }

    
    private int idOf(Position state) {
        Integer id = stateIds.get(state);
        if (id == null) throw new IllegalStateException("Среда перешла в неизвестное состояние: " + state);
        return id;
    }

    
    private static double max(double[] values) {
        double result = Double.NEGATIVE_INFINITY;
        for (double value : values) result = Math.max(result, value);
        return result;
    }

    
    private static void requireRange(String name, double value, double min, double max) {
        if (!Double.isFinite(value) || value < min || value > max) {
            throw new IllegalArgumentException(name + " должен быть в диапазоне [" + min + ", " + max + "]");
        }
    }
}
