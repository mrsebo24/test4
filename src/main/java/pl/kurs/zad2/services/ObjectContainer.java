package pl.kurs.zad2.services;

import pl.kurs.zad2.models.Container;
import pl.kurs.zad2.models.SerializablePredicate;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ObjectContainer <T extends Serializable> implements Serializable {
    private static final long serialVersionUID = 42L;

    private SerializablePredicate<T> condition;
    private Container<T> container;

    public ObjectContainer(SerializablePredicate<T> condition) {
        this.condition = condition;
        this.container = new Container<>();
    }

    public void storeToFile(String fileName, SerializablePredicate<T> condition, Function<T, String> patternForStore){
        List<T> withFilter = getWithFilter(condition);
        try (
                FileWriter fw = new FileWriter(fileName);
                BufferedWriter bw = new BufferedWriter(fw)
                ){
            if(!withFilter.isEmpty()) {
                for (T t : withFilter) {
                    bw.write(patternForStore.apply(t));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean add(T object){
        boolean result = true;
        if(!condition.test(object)){
            result = false;
        }else {
            addToNextPresentContainer(object);
        }
        return result;
    }

    public void removeIf(SerializablePredicate<T> predicate){
        int size = container.size();
        int index = 0;
        Container<T> current = container;
        while (index < size){
            index++;
            if(predicate.test(current.getFirst())){
                current.remove(current.getFirst());
            }else {
                current = current.getSecond();
            }
        }
    }

    public List<T> getWithFilter(SerializablePredicate<T> predicate){
        List<T> result = new ArrayList<>();
        int size = container.size();
        for (int i = 0; i < size; i++) {
            if (predicate.test(container.get(i).getFirst())){
                result.add(container.get(i).getFirst());
            }
        }return result;
    }

    public void storeToFile(String fileName){
        if(fileName != null) {
            try (
                    FileOutputStream fos = new FileOutputStream(fileName);
                    ObjectOutputStream oos = new ObjectOutputStream(fos);
            ) {
                oos.writeObject(this);
            } catch (IOException e) {
                throw new RuntimeException(e.fillInStackTrace());
            }
        }else throw new NullPointerException("Passed null fileName");
    }

    public static <T extends Serializable> ObjectContainer<T> fromFile(String fileName){
        if(fileName != null) {
            ObjectContainer<T> st = null;
            try (
                    FileInputStream fis = new FileInputStream(fileName);
                    ObjectInputStream ois = new ObjectInputStream(fis);
            ) {
                st = (ObjectContainer<T>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                throw new RuntimeException("File is empty or not exist");
            } catch (ClassCastException e) {
                throw new RuntimeException("Cannot cast");
            }
            return st;
        }else throw new NullPointerException("Passed null fileName");
    }

    private void addToNextPresentContainer(T object){
        Container<T> lastPresentContainer = container.getLastPresentContainer();
        lastPresentContainer.setFirst(object);
        lastPresentContainer.setSecond(new Container<>());
    }
}
