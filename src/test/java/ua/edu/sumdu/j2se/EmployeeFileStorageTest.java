package ua.edu.sumdu.j2se;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести класу {@link EmployeeFileStorage}: формат запису у файл,
 * відновлення всіх типів працівників, відсутній файл і некоректні рядки.
 */
class EmployeeFileStorageTest {

    /**
     * Тимчасова папка, яку JUnit створює перед кожним тестом і видаляє після нього.
     */
    @TempDir
    Path tempDir;

    /**
     * Створює список з працівниками всіх п'яти типів.
     *
     * @return список працівників
     */
    private List<Employee> allTypes() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com"));
        employees.add(new ContractEmployee("Олена", Position.TESTER, 30, 25000.0, "olena@mail.com", 12));
        employees.add(new FullTimeEmployee("Петро", Position.MANAGER, 40, 40000.0, "petro@mail.com",
                10000.0));
        employees.add(new Intern("Анна", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6, "СумДУ"));
        employees.add(new TeamLead("Максим", Position.DEVELOPER, 35, 60000.0, "maksym@mail.com",
                20000.0, 5));
        return employees;
    }

    /**
     * Кожен працівник записується одним рядком: тип і поля через роздільник.
     */
    @Test
    void shouldWriteOneLinePerEmployee() throws IOException {
        Path file = tempDir.resolve("input.txt");
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com"));
        employees.add(new TeamLead("Максим", Position.DEVELOPER, 35, 60000.0, "maksym@mail.com",
                20000.0, 5));

        EmployeeFileStorage.save(employees, file.toString());

        List<String> expected = new ArrayList<>();
        expected.add("Employee;Іван;DEVELOPER;25;30000.0;ivan@mail.com");
        expected.add("TeamLead;Максим;DEVELOPER;35;60000.0;maksym@mail.com;20000.0;5");
        assertEquals(expected, Files.readAllLines(file));
    }

    /**
     * Після запису і читання виходять ті самі об'єкти тих самих класів.
     */
    @Test
    void shouldRestoreAllTypesAfterSaveAndLoad() {
        String file = tempDir.resolve("input.txt").toString();
        List<Employee> employees = allTypes();

        EmployeeFileStorage.save(employees, file);
        List<Employee> loaded = EmployeeFileStorage.load(file);

        assertEquals(employees, loaded);
        assertInstanceOf(Intern.class, loaded.get(3));
        assertInstanceOf(TeamLead.class, loaded.get(4));
    }

    /**
     * Повторний запис замінює старий вміст файлу.
     */
    @Test
    void shouldReplaceOldContentWhenSaving() {
        String file = tempDir.resolve("input.txt").toString();
        List<Employee> employees = allTypes();
        EmployeeFileStorage.save(employees, file);

        employees.remove(0);
        EmployeeFileStorage.save(employees, file);

        assertEquals(employees, EmployeeFileStorage.load(file));
    }

    /**
     * Якщо файлу немає, повертається порожній список.
     */
    @Test
    void shouldReturnEmptyListWhenFileMissing() {
        String file = tempDir.resolve("missing.txt").toString();

        assertTrue(EmployeeFileStorage.load(file).isEmpty());
    }

    /**
     * Некоректні та порожні рядки пропускаються, коректні зчитуються.
     */
    @Test
    void shouldSkipInvalidLines() throws IOException {
        Path file = tempDir.resolve("input.txt");
        List<String> lines = new ArrayList<>();
        lines.add("Employee;Іван;DEVELOPER;25;30000.0;ivan@mail.com");
        lines.add("");
        lines.add("Manager;Іван;DEVELOPER;25;30000.0;ivan@mail.com");
        lines.add("Intern;Анна;DEVELOPER;20;15000.0;anna@mail.com;6");
        lines.add("Employee;Іван;DEVELOPER;abc;30000.0;ivan@mail.com");
        lines.add("Employee;Іван;BOSS;25;30000.0;ivan@mail.com");
        lines.add("Employee;Іван;DEVELOPER;10;30000.0;ivan@mail.com");
        lines.add("Intern;Анна;DEVELOPER;20;15000.0;anna@mail.com;6;СумДУ");
        Files.write(file, lines);

        List<Employee> expected = new ArrayList<>();
        expected.add(new Employee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com"));
        expected.add(new Intern("Анна", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6, "СумДУ"));
        assertEquals(expected, EmployeeFileStorage.load(file.toString()));
    }
}