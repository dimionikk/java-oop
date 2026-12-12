package ua.edu.sumdu.j2se;

/**
 * Виняток, який кидається, коли після зміни працівник збігається
 * з іншим працівником, який уже є в компанії окремим записом.
 */
public class DuplicateEmployeeException extends RuntimeException {

    /**
     * Створює виняток з повідомленням для користувача.
     *
     * @param message опис помилки
     */
    public DuplicateEmployeeException(String message) {
        super(message);
    }
}