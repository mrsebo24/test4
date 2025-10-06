package pl.kurs.zad1.services;

import pl.kurs.zad1.exceptions.DuplicatedElementOnListException;
import pl.kurs.zad1.exceptions.InvalidStringContainerPatternException;
import pl.kurs.zad1.exceptions.InvalidStringContainerValueException;
import pl.kurs.zad1.models.Container;
import pl.kurs.zad1.models.PostalCodeAndDateTime;
import java.io.*;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

public class StringContainer implements Serializable {
    private static final long serialVersionUID = 42L;

    private final String codeRegex;
    private final Pattern patternRegex;
    private boolean duplicate;
    // efektem dwoch klas z models jest taki efekt ze mamy jedno pole ktore jest 'lista' obiektow z kodem pocztowym i data stworzenia,
    // uwazam ze to bylo jedyne sluszne rozwiazanie bo jest mniej pol i ladniej to wyglada :)
    private Container<PostalCodeAndDateTime> container;

    //tutaj stworzylem dwie przeciazone fabryczne metody gdyz w zwyklych konstruktorach nie chcialem wciskac logiki,
    // jesli metoda statyczna nie wywala bledu to wtedy konstruktor jest uzyty i jedynie przypisuje
    //wartosci do pol czyli to do czego jest stworzony chociaz troche duzo kodu sie zrobilo ale napisz co o tym myslisz
    public static StringContainer create(String pattern){
        Pattern compile = Pattern.compile(pattern);
        if(compile.matcher(pattern).matches()){
            throw new InvalidStringContainerPatternException("Bad pattern");
        }else {
            return new StringContainer(pattern);
        }
    }

    public static StringContainer create(String pattern, boolean duplicatedNotAllowed){
        Pattern compile = Pattern.compile(pattern);
        if(compile.matcher(pattern).matches()){
            throw new InvalidStringContainerPatternException("Bad pattern");
        }else {
            return new StringContainer(pattern, duplicatedNotAllowed);
        }
    }

    private StringContainer(String pattern) {
        this.codeRegex = pattern;
        this.patternRegex = Pattern.compile(codeRegex);
        this.duplicate = false;
        this.container = new Container<>();
    }

    private StringContainer(String pattern, boolean duplicate) {
        this.codeRegex = pattern;
        this.patternRegex = Pattern.compile(codeRegex);
        this.duplicate = duplicate;
        this.container = new Container<>();
    }

    public static StringContainer fromFile(String fileName){
        if(fileName != null) {
            StringContainer st = null;
            try (
                    FileInputStream fis = new FileInputStream(fileName);
                    ObjectInputStream ois = new ObjectInputStream(fis);
            ) {
                st = (StringContainer) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                throw new RuntimeException("File is empty or not exist");
            } catch (ClassCastException e) {
                throw new RuntimeException("Passed file with different objects");
            }
            return st;
        }else throw new NullPointerException("Passed null fileName");
    }
    
    //public
    public void add(String code) {
        if (code == null) {
            throw new NullPointerException("Null value");
        } else if (!patternRegex.matcher(code).matches()) {
            throw new InvalidStringContainerValueException("Bad value");
        } else {
            if (!duplicate) {
                this.addToNextPresentContainer(code);
            } else {
                if (!this.contains(code)) {
                    this.addToNextPresentContainer(code);
                } else throw new DuplicatedElementOnListException("Duplicated value");
            }
        }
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

    public boolean remove(int index) {
        boolean result = false;
        if (container == null || container.getFirst() == null || index < 0) {
            result = false;
        }
        if (index == 0) {
            container = container.getSecond();
            result = true;
        }

//        Container<PostalCodeAndDateTime> previous = container;
        if (container == null) {
            return false;
        }
        Container<PostalCodeAndDateTime> previous = container;
        Container<PostalCodeAndDateTime> current = container.getSecond();
        int currentIndex = 1;

        while (current.getSecond() != null) {
            if (currentIndex == index) {
                previous.setSecond(current.getSecond());
                result = true;
            }
            previous = current;
            current = current.getSecond();
            currentIndex++;
        }

        return result;
    }

    public boolean remove(String postalCode){
        if (container == null || container.getFirst() == null || postalCode == null) {
            return false;
        }
        if (container.getFirst() != null &&
                postalCode.equals(container.getFirst().getPostalCode())) {
            container = container.getSecond();
            return true;
        }
        Container<PostalCodeAndDateTime> previous = container;
        Container<PostalCodeAndDateTime> current = container.getSecond();
        while (current != null) {
            if (current.getFirst() != null &&
                    postalCode.equals(current.getFirst().getPostalCode())) {
                previous.setSecond(current.getSecond());
                return true;
            }
            previous = current;
            current = current.getSecond();
        }
        return false;
    }

    public StringContainer getDataBetween(LocalDateTime dateFrom, LocalDateTime dateTo){
        StringContainer result = this;
        //.getFirst()
        if(result.container == null){
            result = new StringContainer(codeRegex, duplicate);
        }else {
            if(dateFrom == null && dateTo == null){
                result = new StringContainer(codeRegex, duplicate);
            }else {
                if (dateFrom != null) {
                    result = getCustomContainersDateFrom(dateFrom, result);
                }
                if (dateTo != null && result.size() > 0) {
                    result = getCustomContainersDateTo(dateTo, result);
                }
            }
        }
        return result;
    }

    public PostalCodeAndDateTime get(int index){
        if(size() < index + 1){
            throw new ArrayIndexOutOfBoundsException();
        }
        Container<PostalCodeAndDateTime> current = container;
        PostalCodeAndDateTime result = null;
        int currentIndex = 0;
        while (currentIndex <= index){
            if(currentIndex != index){
                current = current.getSecond();
                currentIndex++;
            }else {
                result = current.getFirst();
                if(index == 0){
                    currentIndex++;
                }
                currentIndex += index;
            }
        }return result;
    }

    public int size(){
        int count = 0;
        Container<PostalCodeAndDateTime> current = container;

        while (current != null) {
            if (current.getFirst() != null) {
                count++;
            }
            current = current.getSecond();
        }
        return count;
    }
    
    //private
    private void addToNextPresentContainer(String postalCode){
        Container<PostalCodeAndDateTime> lastPresentContainer = getLastPresentContainer();
        lastPresentContainer.setFirst(new PostalCodeAndDateTime(postalCode, LocalDateTime.now()));
        lastPresentContainer.setSecond(new Container<>());
    }

    private boolean contains(String object){
        boolean result = false;
        for (int i = 0; i < size(); i++) {
            if(get(i).getPostalCode().equals(object)){
                result = true;
            }
        }return result;
    }

    private Container<PostalCodeAndDateTime> getLastPresentContainer(){
        Container<PostalCodeAndDateTime> result = null;
        Container<PostalCodeAndDateTime> currentToCheck = container;
        boolean isLastElement = false;
        while (!isLastElement){
            if(currentToCheck.getFirst() != null){
                currentToCheck = currentToCheck.getSecond();
            }
            else {
                isLastElement = true;
                result = currentToCheck;
            }
        }return result;
    }
    private StringContainer getCustomContainersDateFrom(LocalDateTime dateFrom, StringContainer stringContainer) {
        int size = stringContainer.size();
        Container<PostalCodeAndDateTime> finalContainer = null;
        Container<PostalCodeAndDateTime> tail = null;
        Container<PostalCodeAndDateTime> current;

        for (int i = 0; i < size; i++) {
            current = stringContainer.getContainer(i);

            if (isDateFrom(dateFrom, current.getFirst().getDateTimeCreated())) {
                if (finalContainer == null) {
                    finalContainer = current;
                    tail = finalContainer;
                } else {
                    tail.setSecond(tail.getSecond());
                }
            }
        }

        StringContainer result = StringContainer.create(codeRegex, duplicate);
        result.setContainer(finalContainer);
        return result;
    }

    private StringContainer getCustomContainersDateTo(LocalDateTime dateTo, StringContainer stringContainer) {
        int size = stringContainer.size();
        Container<PostalCodeAndDateTime> finalContainer = null;
        Container<PostalCodeAndDateTime> tail = null;
        Container<PostalCodeAndDateTime> current;

        for (int i = 0; i < size; i++) {
            current = stringContainer.getContainer(i);

            if (isDateTo(dateTo, current.getFirst().getDateTimeCreated())) {
                if (finalContainer == null) {
                    finalContainer = current;
                    tail = finalContainer;
                } else {
                    tail.setSecond(tail.getSecond());
                }
            }
        }

        StringContainer result = StringContainer.create(codeRegex, duplicate);
        result.setContainer(finalContainer);
        return result;
    }

    private Container<PostalCodeAndDateTime> getContainer(int index) {
        if (index < 0 || index >= size()) {
            throw new ArrayIndexOutOfBoundsException();
        }

        Container<PostalCodeAndDateTime> current = container;
        int currentIndex = 0;

        while (currentIndex < index) {
            current = current.getSecond();
            currentIndex++;
        }
        return current;
    }

    private void setContainer(Container<PostalCodeAndDateTime> container) {
        this.container = container;
    }

    private boolean isDateFrom(LocalDateTime dateFrom, LocalDateTime dateToCheck){
        return dateToCheck.isAfter(dateFrom) || dateFrom.equals(dateToCheck);
    }
    private boolean isDateTo(LocalDateTime dateTo, LocalDateTime dateToCheck){
        return dateToCheck.isBefore(dateTo) || dateTo.equals(dateToCheck);
    }

}
