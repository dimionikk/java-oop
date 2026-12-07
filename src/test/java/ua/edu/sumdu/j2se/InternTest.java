package ua.edu.sumdu.j2se;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести класу {@link Intern}: створення об'єкта,
 * перевірка вхідних даних, виведення і порівняння.
 */
class InternTest {

    /**
     * Створює стажиста з коректними даними.
     *
     * @return коректний стажист
     */
    private Intern validIntern() {
        return new Intern("Анна", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6, "СумДУ");
    }

    /**
     * Коректні дані створюють об'єкт з тими самими значеннями.
     */
    @Test
    void shouldCreateInternWithValidData() {
        Intern intern = validIntern();

        assertEquals("Анна", intern.getName());
        assertEquals(6, intern.getContractMonths());
        assertEquals("СумДУ", intern.getUniversity());
    }

    /**
     * Порожній навчальний заклад спричиняє виняток.
     */
    @Test
    void shouldThrowExceptionWhenUniversityBlank() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new Intern("Анна", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6, "  ");
            }
        });
    }

    /**
     * Некоректні дані батьківського класу перевіряються і в похідному класі.
     */
    @Test
    void shouldThrowExceptionWhenInvalidParentData() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new Intern("Анна", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 0, "СумДУ");
            }
        });
    }

    /**
     * Через посилання базового типу викликається toString() похідного класу.
     */
    @Test
    void shouldUseOwnToStringThroughBaseReference() {
        Employee employee = validIntern();

        assertEquals("Intern{uuid=" + employee.getUuid()
                        + ", name='Анна', position=Розробник, age=20, salary=15000.0, "
                        + "email='anna@mail.com', contractMonths=6, university='СумДУ'}",
                employee.toString());
    }

    /**
     * Стажисти з різним навчальним закладом не рівні.
     */
    @Test
    void shouldNotBeEqualWhenUniversityDiffers() {
        Intern first = validIntern();
        Intern second = validIntern();

        second.setUniversity("КПІ");

        assertNotEquals(first, second);
    }
}