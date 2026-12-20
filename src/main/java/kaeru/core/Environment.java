package kaeru.core;

public interface Environment {

    Transition step(Position state, Action action);
    boolean isTerminal(Position state);

}
