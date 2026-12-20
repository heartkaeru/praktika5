package kaeru.graph;


@FunctionalInterface
public interface EdgeConsumer {

    void accept(int to, long weight);
}
