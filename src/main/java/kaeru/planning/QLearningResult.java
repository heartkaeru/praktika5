package kaeru.planning;

import kaeru.core.Action;
import kaeru.core.Position;


public final class QLearningResult {
    
    private final double[][] qValues;
    
    private final int[][] visits;
    
    private final double[] episodeReturns;
    
    private final int successfulEpisodes;
    
    private final long totalSteps;
    
    private final Position[] greedyPath;

    
    QLearningResult(double[][] qValues, int[][] visits, double[] episodeReturns,
                    int successfulEpisodes, long totalSteps, Position[] greedyPath) {
        this.qValues = copy(qValues);
        this.visits = copy(visits);
        this.episodeReturns = episodeReturns.clone();
        this.successfulEpisodes = successfulEpisodes;
        this.totalSteps = totalSteps;
        this.greedyPath = greedyPath.clone();
    }

    
    public double[][] qValues() {
        return copy(qValues);
    }

    
    public int[][] visits() {
        return copy(visits);
    }

    
    public double[] episodeReturns() {
        return episodeReturns.clone();
    }

    
    public int episodes() {
        return episodeReturns.length;
    }

    
    public int successfulEpisodes() {
        return successfulEpisodes;
    }

    
    public long totalSteps() {
        return totalSteps;
    }

    
    public Position[] greedyPath() {
        return greedyPath.clone();
    }

    
    public int pathLength() {
        return greedyPath.length == 0 ? -1 : greedyPath.length - 1;
    }

    
    private static double[][] copy(double[][] source) {
        double[][] result = new double[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }

    
    private static int[][] copy(int[][] source) {
        int[][] result = new int[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }
}
