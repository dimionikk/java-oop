package ua.edu.sumdu.j2se;

import java.util.UUID;

/**
 * Контракт для об'єктів, що мають унікальний ідентифікатор UUID.
 */
public interface Identifiable {

    /**
     * Повертає унікальний ідентифікатор об'єкта.
     *
     * @return UUID об'єкта
     */
    UUID getUuid();
}