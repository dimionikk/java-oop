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
 * відновлення всіх типів працівників, відсутній файл і некоректні рядки,
 * а також запис і читання компанії з кількістю працівників.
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

    /**
     * Створює компанію з працівниками всіх п'яти типів і різною кількістю.
     *
     * @return компанія з працівниками
     */
    private Company companyWithAllTypes() {
        Company company = new Company("IT Solutions");
        List<Employee> employees = allTypes();
        for (int i = 0; i < employees.size(); i++) {
            company.addNewEmployee(employees.get(i), i + 1);
        }
        return company;
    }

    /**
     * Компанія записується рядком з назвою, а кожен працівник — рядком з кількістю на початку.
     */
    @Test
    void shouldWriteCompanyLineAndQuantities() throws IOException {
        Path file = tempDir.resolve("input.txt");
        Company company = new Company("IT Solutions");
        company.addNewEmployee(new Employee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com"), 2);
        company.addNewEmployee(new TeamLead("Максим", Position.DEVELOPER, 35, 60000.0, "maksym@mail.com",
                20000.0, 5), 1);

        EmployeeFileStorage.saveCompany(company, file.toString());

        List<String> expected = new ArrayList<>();
        expected.add("Company;IT Solutions");
        expected.add("2;Employee;Іван;DEVELOPER;25;30000.0;ivan@mail.com");
        expected.add("1;TeamLead;Максим;DEVELOPER;35;60000.0;maksym@mail.com;20000.0;5");
        assertEquals(expected, Files.readAllLines(file));
    }

    /**
     * Після запису і читання виходить компанія з тією самою назвою,
     * тими самими працівниками тих самих класів і тими самими кількостями.
     */
    @Test
    void shouldRestoreCompanyAfterSaveAndLoad() throws IOException {
        String file = tempDir.resolve("input.txt").toString();
        Company company = companyWithAllTypes();

        EmployeeFileStorage.saveCompany(company, file);
        Company loaded = EmployeeFileStorage.loadCompany(file);

        assertEquals(company, loaded);
        assertInstanceOf(Intern.class, loaded.getEmployees().get(3));
        assertEquals(5, loaded.getQuantity(loaded.getEmployees().get(4)));
    }

    /**
     * Однакові працівники у файлі об'єднуються в один запис із сумою кількостей.
     */
    @Test
    void shouldMergeSameEmployeesWhenLoadingCompany() throws IOException {
        Path file = tempDir.resolve("input.txt");
        List<String> lines = new ArrayList<>();
        lines.add("Company;IT Solutions");
        lines.add("2;Employee;Іван;DEVELOPER;25;30000.0;ivan@mail.com");
        lines.add("3;Employee;Іван;DEVELOPER;25;30000.0;ivan@mail.com");
        Files.write(file, lines);

        Company company = EmployeeFileStorage.loadCompany(file.toString());

        Employee ivan = new Employee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com");
        assertEquals(1, company.getEmployees().size());
        assertEquals(5, company.getQuantity(ivan));
    }

    /**
     * Рядки з некоректною кількістю або даними працівника пропускаються, коректні зчитуються.
     */
    @Test
    void shouldSkipInvalidLinesInCompanyFile() throws IOException {
        Path file = tempDir.resolve("input.txt");
        List<String> lines = new ArrayList<>();
        lines.add("");
        lines.add("Company;IT Solutions");
        lines.add("1;Employee;Іван;DEVELOPER;25;30000.0;ivan@mail.com");
        lines.add("abc;Employee;Олег;DEVELOPER;25;30000.0;oleg@mail.com");
        lines.add("0;Employee;Олег;DEVELOPER;25;30000.0;oleg@mail.com");
        lines.add("-1;Employee;Олег;DEVELOPER;25;30000.0;oleg@mail.com");
        lines.add("Employee;Олег;DEVELOPER;25;30000.0;oleg@mail.com");
        lines.add("2");
        lines.add("1;Employee;Олег;BOSS;25;30000.0;oleg@mail.com");
        lines.add("");
        lines.add("2;Intern;Анна;DEVELOPER;20;15000.0;anna@mail.com;6;СумДУ");
        Files.write(file, lines);

        Company company = EmployeeFileStorage.loadCompany(file.toString());

        Company expected = new Company("IT Solutions");
        expected.addNewEmployee(new Employee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com"), 1);
        expected.addNewEmployee(new Intern("Анна", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6,
                "СумДУ"), 2);
        assertEquals(expected, company);
    }

    /**
     * Якщо файлу немає, читання компанії спричиняє IOException.
     */
    @Test
    void shouldThrowExceptionWhenCompanyFileMissing() {
        String file = tempDir.resolve("missing.txt").toString();

        assertThrows(IOException.class, () -> EmployeeFileStorage.loadCompany(file));
    }

    /**
     * Якщо файл порожній, перший рядок не є рядком компанії або назва порожня,
     * читання компанії спричиняє виняток.
     */
    @Test
    void shouldThrowExceptionWhenCompanyLineInvalid() throws IOException {
        Path empty = tempDir.resolve("empty.txt");
        Files.write(empty, new ArrayList<String>());
        Path noCompany = tempDir.resolve("no-company.txt");
        List<String> employeeOnly = new ArrayList<>();
        employeeOnly.add("1;Employee;Іван;DEVELOPER;25;30000.0;ivan@mail.com");
        Files.write(noCompany, employeeOnly);
        Path blankName = tempDir.resolve("blank-name.txt");
        List<String> blankNameLines = new ArrayList<>();
        blankNameLines.add("Company; ");
        Files.write(blankName, blankNameLines);

        assertThrows(IllegalArgumentException.class, () -> EmployeeFileStorage.loadCompany(empty.toString()));
        assertThrows(IllegalArgumentException.class,
                () -> EmployeeFileStorage.loadCompany(noCompany.toString()));
        assertThrows(IllegalArgumentException.class,
                () -> EmployeeFileStorage.loadCompany(blankName.toString()));
    }
}