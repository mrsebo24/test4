package pl.kurs.zad1.exceptions;

public class DuplicatedElementOnListException extends RuntimeException{
    public DuplicatedElementOnListException(String message) {
        super(message);
    }
}
