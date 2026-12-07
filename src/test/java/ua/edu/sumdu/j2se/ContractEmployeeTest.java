package ua.edu.sumdu.j2se;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести класу {@link ContractEmployee}: створення об'єкта,
 * перевірка вхідних даних, виведення і порівняння.
 */
class ContractEmployeeTest {

    /**
     * Створює працівника за контрактом з коректними даними.
     *
     * @return коректний працівник за контрактом
     */
    private ContractEmployee validContractEmployee() {
        return new ContractEmployee("Олена", Position.TESTER, 30, 28000.0, "olena@mail.com", 12);
    }

    /**
     * Коректні дані створюють об'єкт з тими самими значеннями.
     */
    @Test
    void shouldCreateContractEmployeeWithValidData() {
        ContractEmployee employee = validContractEmployee();

        assertEquals("Олена", employee.getName());
        assertEquals(12, employee.getContractMonths());
    }

    /**
     * Недодатний термін контракту спричиняє виняток.
     */
    @Test
    void shouldThrowExceptionWhenContractMonthsNotPositive() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new ContractEmployee("Олена", Position.TESTER, 30, 28000.0, "olena@mail.com", 0);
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
                new ContractEmployee("Олена", Position.TESTER, 10, 28000.0, "olena@mail.com", 12);
            }
        });
    }

    /**
     * Через посилання базового типу викликається toString() похідного класу.
     */
    @Test
    void shouldUseOwnToStringThroughBaseReference() {
        Employee employee = validContractEmployee();

        assertEquals("ContractEmployee{uuid=" + employee.getUuid()
                        + ", name='Олена', position=Тестувальник, age=30, "
                        + "salary=28000.0, email='olena@mail.com', contractMonths=12}",
                employee.toString());
    }

    /**
     * Працівники з різним терміном контракту не рівні.
     */
    @Test
    void shouldNotBeEqualWhenContractMonthsDiffer() {
        ContractEmployee first = validContractEmployee();
        ContractEmployee second = validContractEmployee();

        second.setContractMonths(24);

        assertNotEquals(first, second);
    }
}