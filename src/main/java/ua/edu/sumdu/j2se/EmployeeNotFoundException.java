package ua.edu.sumdu.j2se;

/**
 * Виняток, який кидається при спробі змінити або видалити працівника,
 * якого немає в компанії.
 */
public class EmployeeNotFoundException extends RuntimeException {

    /**
     * Створює виняток з повідомленням для користувача.
     *
     * @param message опис помилки
     */
    public EmployeeNotFoundException(String message) {
        super(message);
    }
}