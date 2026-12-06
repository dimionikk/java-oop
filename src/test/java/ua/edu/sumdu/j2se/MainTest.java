package ua.edu.sumdu.j2se;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести методів пошуку класу {@link Main}: пошук за частиною імені,
 * за посадою, за діапазоном зарплати, порожній результат
 * і незмінність списку після пошуку.
 */
class MainTest {

    /**
     * Створює список з працівниками всіх п'яти типів.
     *
     * @return список працівників
     */
    private List<Employee> employees() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("Іван Петренко", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com"));
        employees.add(new ContractEmployee("Олена Коваль", Position.TESTER, 30, 25000.0, "olena@mail.com",
                12));
        employees.add(new FullTimeEmployee("Петро Сидоренко", Position.MANAGER, 40, 40000.0,
                "petro@mail.com", 10000.0));
        employees.add(new Intern("Анна Мельник", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6,
                "СумДУ"));
        employees.add(new TeamLead("Максим Бондар", Position.DEVELOPER, 35, 60000.0, "maksym@mail.com",
                20000.0, 5));
        return employees;
    }

    /**
     * Пошук за ім'ям знаходить усіх, чиє ім'я містить текст, незалежно від регістру.
     */
    @Test
    void shouldFindByPartOfNameIgnoringCase() {
        List<Employee> employees = employees();

        List<Employee> expected = new ArrayList<>();
        expected.add(employees.get(0));
        expected.add(employees.get(2));
        assertEquals(expected, Main.findByName(employees, "ПЕТР"));
    }

    /**
     * Пошук за посадою знаходить усіх працівників з цією посадою.
     */
    @Test
    void shouldFindByPosition() {
        List<Employee> employees = employees();

        List<Employee> expected = new ArrayList<>();
        expected.add(employees.get(0));
        expected.add(employees.get(3));
        expected.add(employees.get(4));
        assertEquals(expected, Main.findByPosition(employees, Position.DEVELOPER));
    }

    /**
     * Пошук за зарплатою включає працівників, зарплата яких дорівнює межам діапазону.
     */
    @Test
    void shouldFindBySalaryRangeIncludingBounds() {
        List<Employee> employees = employees();

        List<Employee> expected = new ArrayList<>();
        expected.add(employees.get(0));
        expected.add(employees.get(1));
        expected.add(employees.get(2));
        assertEquals(expected, Main.findBySalaryRange(employees, 25000.0, 40000.0));
    }

    /**
     * Якщо жоден працівник не підходить, кожен метод пошуку повертає порожній список.
     */
    @Test
    void shouldReturnEmptyListWhenNothingFound() {
        List<Employee> employees = employees();

        assertTrue(Main.findByName(employees, "Ярослав").isEmpty());
        assertTrue(Main.findByPosition(employees, Position.DESIGNER).isEmpty());
        assertTrue(Main.findBySalaryRange(employees, 70000.0, 90000.0).isEmpty());
    }

    /**
     * Після пошуку список містить тих самих працівників у тому самому порядку.
     */
    @Test
    void shouldNotChangeListDuringSearch() {
        List<Employee> employees = employees();
        List<Employee> before = new ArrayList<>(employees);

        Main.findByName(employees, "петр");
        Main.findByPosition(employees, Position.DEVELOPER);
        Main.findBySalaryRange(employees, 25000.0, 40000.0);

        assertEquals(before, employees);
    }
}