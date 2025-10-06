package pl.kurs.zad2.models;

import java.io.Serializable;
import java.util.Objects;

//tutaj skorzystalem juz z container z poprzedniego zadania jednak niektore metody stwierdzilem ze tutaj umieszcze :)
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


    public boolean remove(T object){
        if(this.first.equals(object)){
            if(this.second.first == null){
                this.first = null;
                this.second = null;
            }else {
                this.first = this.second.first;
                this.second = this.second.second;
            }
        }else {
            Container<T> previous = this;
            Container<T> current = this.second;
            while (current.first != null) {
                if (!current.first.equals(object)) {
                    previous = current;
                    current = current.second;
                } else {
                    current = current.second;
                    previous.second = current;
                }
            }
        }return true;
    }


    public Container<T> getLastPresentContainer(){
        Container<T> result = null;
        Container<T> currentToCheck = this;
        boolean isLastElement = false;
        while (!isLastElement){
            if(currentToCheck.first != null){
                currentToCheck = currentToCheck.second;
            }
            else {
                isLastElement = true;
                result = currentToCheck;
            }
        }return result;
    }

    public Container<T> get(int index){
        if(this.size() < index + 1){
            throw new ArrayIndexOutOfBoundsException();
        }
        Container<T> current = this;
        Container<T> result = null;
        int currentIndex = 0;
        while (currentIndex <= index){
            if(currentIndex != index){
                current = current.second;
                currentIndex++;
            }else {
                result = current;
                if(index == 0){
                    currentIndex++;
                }
                currentIndex += index;
            }
        }return result;
    }

    public int size(){
        int count = 0;
        Container<T> current = this;

        while (current != null) {
            if (current.first != null) {
                count++;
            }
            current = current.second;
        }
        return count;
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
