package ua.edu.sumdu.j2se;

/**
 * Виняток, який кидається, коли поле об'єкта отримує некоректне значення
 * в конструкторі або сетері.
 */
public class InvalidFieldValueException extends IllegalArgumentException {

    /**
     * Створює виняток з повідомленням для користувача.
     *
     * @param message опис помилки
     */
    public InvalidFieldValueException(String message) {
        super(message);
    }
}