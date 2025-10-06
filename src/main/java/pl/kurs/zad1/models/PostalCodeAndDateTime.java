package pl.kurs.zad1.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
//tutaj pomyslalem ze dobrze by bylo stworzyc klase dla kodow pocztowych z data stworzenia niz tworzyc jedna klase i dowalic jej duzo pol
public class PostalCodeAndDateTime implements Serializable {
    private static final long serialVersionUID = 42L;

    private String postalCode;
    private LocalDateTime dateTimeCreated;

    public PostalCodeAndDateTime() {
    }

    public PostalCodeAndDateTime(String postalCode, LocalDateTime dateTimeCreated) {
        this.postalCode = postalCode;
        this.dateTimeCreated = dateTimeCreated;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public LocalDateTime getDateTimeCreated() {
        return dateTimeCreated;
    }

    public void setDateTimeCreated(LocalDateTime dateTimeCreated) {
        this.dateTimeCreated = dateTimeCreated;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PostalCodeAndDateTime that = (PostalCodeAndDateTime) o;
        return Objects.equals(postalCode, that.postalCode) && Objects.equals(dateTimeCreated, that.dateTimeCreated);
    }

    @Override
    public int hashCode() {
        return Objects.hash(postalCode, dateTimeCreated);
    }

    @Override
    public String toString() {
        return "PostalCodeAndDateTime{" +
                "postalCode='" + postalCode + '\'' +
                ", dateTimeCreated=" + dateTimeCreated +
                '}';
    }
}
