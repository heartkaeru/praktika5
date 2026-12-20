package kaeru.planning;

import kaeru.core.Action;
import kaeru.core.Position;


public record ValueIterationResult(
        double[] values,
        Action[] policy,
        Position[] path,
        int sweeps,
        long updates,
        boolean converged
) {
    public ValueIterationResult {
        values = values.clone();
        policy = policy.clone();
        path = path.clone();
    }

    @Override
    public double[] values() { return values.clone(); }

    @Override
    public Action[] policy() { return policy.clone(); }

    @Override
    public Position[] path() { return path.clone(); }

    
    public int pathLength() { return path.length == 0 ? -1 : path.length - 1; }
}
