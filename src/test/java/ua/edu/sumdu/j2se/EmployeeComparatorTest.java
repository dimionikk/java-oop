package ua.edu.sumdu.j2se;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести компараторів класу {@link Employee}: сортування за ім'ям, віком і зарплатою.
 */
class EmployeeComparatorTest {
    private final Employee ivan = new FullTimeEmployee("Іван Петренко", Position.DEVELOPER, 25, 30000.0,
            "ivan@mail.com", 5000.0);
    private final Employee olena = new ContractEmployee("Олена Коваль", Position.TESTER, 30, 25000.0,
            "olena@mail.com", 12);
    private final Employee petro = new FullTimeEmployee("Петро Сидоренко", Position.MANAGER, 40, 40000.0,
            "petro@mail.com", 10000.0);
    private final Employee anna = new Intern("Анна Мельник", Position.DEVELOPER, 20, 15000.0, "anna@mail.com",
            6, "СумДУ");
    private final Employee maksym = new TeamLead("Максим Бондар", Position.DEVELOPER, 35, 60000.0,
            "maksym@mail.com", 20000.0, 5);

    /**
     * Створює список працівників у тому ж порядку, що й у файлі input.txt.
     *
     * @return список працівників
     */
    private List<Employee> employees() {
        return new ArrayList<>(List.of(ivan, olena, petro, anna, maksym));
    }

    /**
     * Компаратор за ім'ям сортує працівників в порядку українського алфавіту.
     */
    @Test
    void shouldSortEmployeesByName() {
        List<Employee> employees = employees();

        Collections.sort(employees, Employee.BY_NAME);

        assertEquals(List.of(anna, ivan, maksym, olena, petro), employees);
    }

    /**
     * Компаратор за віком сортує працівників від молодшого до старшого.
     */
    @Test
    void shouldSortEmployeesByAge() {
        List<Employee> employees = employees();

        Collections.sort(employees, Employee.BY_AGE);

        assertEquals(List.of(anna, ivan, olena, maksym, petro), employees);
    }

    /**
     * Компаратор за зарплатою сортує працівників від меншої зарплати до більшої.
     */
    @Test
    void shouldSortEmployeesBySalary() {
        List<Employee> employees = employees();

        Collections.sort(employees, Employee.BY_SALARY);

        assertEquals(List.of(anna, olena, ivan, petro, maksym), employees);
    }

    /**
     * Для працівників з однаковим ім'ям, віком і зарплатою всі компаратори повертають нуль.
     */
    @Test
    void shouldReturnZeroForEqualValues() {
        Employee otherIvan = new ContractEmployee("Іван Петренко", Position.TESTER, 25, 30000.0,
                "ivan2@mail.com", 12);

        assertEquals(0, Employee.BY_NAME.compare(ivan, otherIvan));
        assertEquals(0, Employee.BY_AGE.compare(ivan, otherIvan));
        assertEquals(0, Employee.BY_SALARY.compare(ivan, otherIvan));
    }
}