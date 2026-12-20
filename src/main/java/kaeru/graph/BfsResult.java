package kaeru.graph;


public record BfsResult(int[] path, int[] distances, int visitedVertices) {
    public BfsResult {
        path = path.clone();
        distances = distances.clone();
    }

    @Override
    public int[] path() { return path.clone(); }

    @Override
    public int[] distances() { return distances.clone(); }

    
    public boolean found() { return path.length > 0; }

    
    public int pathLength() { return found() ? path.length - 1 : -1; }
}
