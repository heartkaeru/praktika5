package kaeru.core;

public record Transition(Position nextState, double reward, boolean terminal) {
}
