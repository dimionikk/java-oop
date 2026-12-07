package ua.edu.sumdu.j2se;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести класу {@link EmployeeFileStorage}: формат запису компанії у файл,
 * відновлення компанії з усіма типами працівників і кількостями,
 * об'єднання однакових працівників, некоректні рядки і відсутні дані компанії.
 */
class EmployeeFileStorageTest {

    /**
     * Тимчасова папка, яку JUnit створює перед кожним тестом і видаляє після нього.
     */
    @TempDir
    Path tempDir;

    /**
     * Створює список з працівниками всіх типів.
     *
     * @return список працівників
     */
    private List<Employee> allTypes() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new FullTimeEmployee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com",
                5000.0));
        employees.add(new ContractEmployee("Олена", Position.TESTER, 30, 25000.0, "olena@mail.com", 12));
        employees.add(new FullTimeEmployee("Петро", Position.MANAGER, 40, 40000.0, "petro@mail.com",
                10000.0));
        employees.add(new Intern("Анна", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6, "СумДУ"));
        employees.add(new TeamLead("Максим", Position.DEVELOPER, 35, 60000.0, "maksym@mail.com",
                20000.0, 5));
        return employees;
    }

    /**
     * Створює компанію з працівниками всіх типів і різною кількістю.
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
        company.addNewEmployee(new FullTimeEmployee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com",
                5000.0), 2);
        company.addNewEmployee(new TeamLead("Максим", Position.DEVELOPER, 35, 60000.0, "maksym@mail.com",
                20000.0, 5), 1);

        EmployeeFileStorage.saveCompany(company, file.toString());

        List<String> expected = new ArrayList<>();
        expected.add("Company;IT Solutions");
        expected.add("2;FullTimeEmployee;Іван;DEVELOPER;25;30000.0;ivan@mail.com;5000.0");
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
     * Повторний запис замінює старий вміст файлу.
     */
    @Test
    void shouldReplaceOldContentWhenSavingCompany() throws IOException {
        String file = tempDir.resolve("input.txt").toString();
        EmployeeFileStorage.saveCompany(companyWithAllTypes(), file);

        Company company = new Company("Нова компанія");
        company.addNewEmployee(new FullTimeEmployee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com",
                5000.0), 4);
        EmployeeFileStorage.saveCompany(company, file);

        assertEquals(company, EmployeeFileStorage.loadCompany(file));
    }

    /**
     * Однакові працівники у файлі об'єднуються в один запис із сумою кількостей.
     */
    @Test
    void shouldMergeSameEmployeesWhenLoadingCompany() throws IOException {
        Path file = tempDir.resolve("input.txt");
        List<String> lines = new ArrayList<>();
        lines.add("Company;IT Solutions");
        lines.add("2;FullTimeEmployee;Іван;DEVELOPER;25;30000.0;ivan@mail.com;5000.0");
        lines.add("3;FullTimeEmployee;Іван;DEVELOPER;25;30000.0;ivan@mail.com;5000.0");
        Files.write(file, lines);

        Company company = EmployeeFileStorage.loadCompany(file.toString());

        Employee ivan = new FullTimeEmployee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com",
                5000.0);
        assertEquals(1, company.getEmployees().size());
        assertEquals(5, company.getQuantity(ivan));
    }

    /**
     * Порожні рядки і рядки з некоректною кількістю, невідомим типом, неправильною
     * кількістю полів або некоректними даними працівника пропускаються, коректні зчитуються.
     */
    @Test
    void shouldSkipInvalidLinesInCompanyFile() throws IOException {
        Path file = tempDir.resolve("input.txt");
        List<String> lines = new ArrayList<>();
        lines.add("");
        lines.add("Company;IT Solutions");
        lines.add("1;FullTimeEmployee;Іван;DEVELOPER;25;30000.0;ivan@mail.com;5000.0");
        lines.add("abc;FullTimeEmployee;Олег;DEVELOPER;25;30000.0;oleg@mail.com;5000.0");
        lines.add("0;FullTimeEmployee;Олег;DEVELOPER;25;30000.0;oleg@mail.com;5000.0");
        lines.add("-1;FullTimeEmployee;Олег;DEVELOPER;25;30000.0;oleg@mail.com;5000.0");
        lines.add("FullTimeEmployee;Олег;DEVELOPER;25;30000.0;oleg@mail.com;5000.0");
        lines.add("2");
        lines.add("1;FullTimeEmployee;Олег;BOSS;25;30000.0;oleg@mail.com;5000.0");
        lines.add("1;Manager;Олег;DEVELOPER;25;30000.0;oleg@mail.com");
        lines.add("1;Employee;Олег;DEVELOPER;25;30000.0;oleg@mail.com");
        lines.add("1;Intern;Олег;DEVELOPER;20;15000.0;oleg@mail.com;6");
        lines.add("1;FullTimeEmployee;Олег;DEVELOPER;10;30000.0;oleg@mail.com;5000.0");
        lines.add("");
        lines.add("2;Intern;Анна;DEVELOPER;20;15000.0;anna@mail.com;6;СумДУ");
        Files.write(file, lines);

        Company company = EmployeeFileStorage.loadCompany(file.toString());

        Company expected = new Company("IT Solutions");
        expected.addNewEmployee(new FullTimeEmployee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com",
                5000.0), 1);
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

        assertThrows(IOException.class, new Executable() {
            @Override
            public void execute() throws IOException {
                EmployeeFileStorage.loadCompany(file);
            }
        });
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
        employeeOnly.add("1;FullTimeEmployee;Іван;DEVELOPER;25;30000.0;ivan@mail.com;5000.0");
        Files.write(noCompany, employeeOnly);
        Path blankName = tempDir.resolve("blank-name.txt");
        List<String> blankNameLines = new ArrayList<>();
        blankNameLines.add("Company; ");
        Files.write(blankName, blankNameLines);

        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws IOException {
                EmployeeFileStorage.loadCompany(empty.toString());
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws IOException {
                EmployeeFileStorage.loadCompany(noCompany.toString());
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() throws IOException {
                EmployeeFileStorage.loadCompany(blankName.toString());
            }
        });
    }
}