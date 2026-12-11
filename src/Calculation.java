// Аннотация гарантирует, что в интерфейсе ровно один абстрактный метод
@FunctionalInterface
public interface Calculation<T> {
    double calculate(T value);
}
