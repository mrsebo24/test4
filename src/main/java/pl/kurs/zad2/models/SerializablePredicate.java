package pl.kurs.zad2.models;

import java.io.Serializable;
import java.util.function.Predicate;
//musialem stworzyc interfejs funkcyjny predicate z implementacja serializable bo seryjne funkcje nie implementuja tego i nie mozna zapisac z serializable
@FunctionalInterface
public interface SerializablePredicate<T> extends Predicate<T>, Serializable {
}
