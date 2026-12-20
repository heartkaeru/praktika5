package kaeru.graph;

import kaeru.core.Maze;
import kaeru.core.Position;


public final class MazeGraphAdapter {

    private final Maze maze;
    private final Graph graph;

    
    public MazeGraphAdapter(Maze maze) {
        if (maze == null) throw new IllegalArgumentException("Лабиринт не должен быть null");
        this.maze = maze;
        this.graph = new AdjacencyListGraph(maze.stateCount(), false);

        for (Position state : maze.states()) {
            int from = maze.idOf(state);
            if (maze.isOpen(state.x() + 1, state.y())) {
                graph.addEdge(from, maze.idOf(new Position(state.x() + 1, state.y())), 1);
            }
            if (maze.isOpen(state.x(), state.y() + 1)) {
                graph.addEdge(from, maze.idOf(new Position(state.x(), state.y() + 1)), 1);
            }
        }
    }

    
    public Graph graph() { return graph; }

    
    public int idOf(Position position) { return maze.idOf(position); }

    
    public Position positionOf(int vertex) { return maze.stateAt(vertex); }

    
    public Position[] positionsForPath(int[] path) {
        if (path == null) throw new IllegalArgumentException("Путь не должен быть null");
        Position[] positions = new Position[path.length];
        for (int i = 0; i < path.length; i++) positions[i] = positionOf(path[i]);
        return positions;
    }

    
    public int pathLength(int[] parent, Position target) {
        if (parent == null) throw new IllegalArgumentException("Массив предков не должен быть null");
        if (target == null) throw new IllegalArgumentException("Цель не должна быть null");
        int targetId = idOf(target);
        int startId = idOf(maze.start());
        if (targetId < 0 || targetId >= parent.length) return -1;
        if (targetId != startId && parent[targetId] == -1) return -1;

        int length = 0;
        for (int vertex = targetId; vertex != -1; vertex = parent[vertex]) {
            if (vertex < 0 || vertex >= parent.length || length > parent.length) return -1;
            length++;
        }
        return length - 1;
    }
}
