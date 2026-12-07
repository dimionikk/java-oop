package ua.edu.sumdu.j2se;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести класу {@link FullTimeEmployee}: створення об'єкта,
 * перевірка вхідних даних, виведення і порівняння.
 */
class FullTimeEmployeeTest {

    /**
     * Створює штатного працівника з коректними даними.
     *
     * @return коректний штатний працівник
     */
    private FullTimeEmployee validFullTimeEmployee() {
        return new FullTimeEmployee("Петро", Position.MANAGER, 40, 50000.0, "petro@mail.com",
                10000.0);
    }

    /**
     * Коректні дані створюють об'єкт з тими самими значеннями.
     */
    @Test
    void shouldCreateFullTimeEmployeeWithValidData() {
        FullTimeEmployee employee = validFullTimeEmployee();

        assertEquals("Петро", employee.getName());
        assertEquals(10000.0, employee.getBonus());
    }

    /**
     * Від'ємна премія спричиняє виняток.
     */
    @Test
    void shouldThrowExceptionWhenBonusNegative() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new FullTimeEmployee("Петро", Position.MANAGER, 40, 50000.0, "petro@mail.com", -1.0);
            }
        });
    }

    /**
     * Некоректні дані базового класу перевіряються і в похідному класі.
     */
    @Test
    void shouldThrowExceptionWhenInvalidBaseData() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new FullTimeEmployee("Петро", Position.MANAGER, 40, 50000.0, "petro.mail.com", 10000.0);
            }
        });
    }

    /**
     * Через посилання базового типу викликається toString() похідного класу.
     */
    @Test
    void shouldUseOwnToStringThroughBaseReference() {
        Employee employee = validFullTimeEmployee();

        assertEquals("FullTimeEmployee{uuid=" + employee.getUuid()
                + ", name='Петро', position=Менеджер, age=40, salary=50000.0, "
                + "email='petro@mail.com', bonus=10000.0}", employee.toString());
    }

    /**
     * Працівники з різною премією не рівні.
     */
    @Test
    void shouldNotBeEqualWhenBonusDiffers() {
        FullTimeEmployee first = validFullTimeEmployee();
        FullTimeEmployee second = validFullTimeEmployee();

        second.setBonus(20000.0);

        assertNotEquals(first, second);
    }
}