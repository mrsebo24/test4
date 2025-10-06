package pl.kurs.zad1.models;

import java.io.Serializable;
import java.util.Objects;
//podjalem decyzje ze stworze cos w stylu listy wiazanej wiesz o co chodzi :)
public class Container<T extends Serializable> implements Serializable {
    private static final long serialVersionUID = 42L;

    private T first;
    private Container<T> second;

    public Container() {
    }

    public Container(T first, Container<T> second) {
        this.first = first;
        this.second = second;
    }

    public T getFirst() {
        return first;
    }

    public void setFirst(T first) {
        this.first = first;
    }

    public Container<T> getSecond() {
        return second;
    }

    public void setSecond(Container<T> second) {
        this.second = second;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Container<?> container = (Container<?>) o;
        return Objects.equals(first, container.first) && Objects.equals(second, container.second);
    }

    @Override
    public int hashCode() {
        return Objects.hash(first, second);
    }

    @Override
    public String toString() {
        return "Conteiner{" +
                "first=" + first +
                '}';
    }
}
