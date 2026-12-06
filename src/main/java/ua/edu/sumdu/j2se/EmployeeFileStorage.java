package ua.edu.sumdu.j2se;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Збереження працівників у текстовий файл і читання їх з файлу.
 * Кожен працівник займає один рядок у форматі {@link Employee#toFileLine()}:
 * назва класу, потім значення полів через {@link Employee#SEPARATOR}
 * у порядку параметрів конструктора.
 * Файл компанії починається з рядка {@code Company;Назва},
 * а перед кожним працівником у ньому записана його кількість.
 */
public class EmployeeFileStorage {
    private static final String COMPANY_TYPE = "Company";

    /**
     * Зчитує компанію з файлу. Перший непорожній рядок має містити дані компанії,
     * кожен наступний — кількість і працівника, якого додано через
     * {@link Company#addNewEmployee(Employee, int)}. Однакові працівники
     * об'єднуються в один запис із сумою кількостей. Рядок з некоректними даними
     * пропускається з повідомленням, решта рядків зчитується далі.
     *
     * @param fileName шлях до файлу
     * @return зчитана компанія
     * @throws IOException              якщо файл не знайдено або не вдалося прочитати
     * @throws IllegalArgumentException якщо у файлі немає коректних даних компанії
     */
    public static Company loadCompany(String fileName) throws IOException {
        Company company = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                if (company == null) {
                    company = parseCompany(line);
                } else {
                    try {
                        addEmployeeLine(company, line);
                    } catch (IllegalArgumentException e) {
                        System.out.println("Рядок " + lineNumber + " пропущено: " + e.getMessage());
                    }
                }
            }
        }
        if (company == null) {
            throw new IllegalArgumentException("Файл " + fileName + " не містить даних компанії.");
        }
        System.out.println("Зчитано компанію \"" + company.getName() + "\" з файлу " + fileName
                + ", працівників: " + company.getEmployees().size() + ".");
        return company;
    }

    /**
     * Записує компанію у файл: спочатку рядок з назвою компанії,
     * потім по рядку на кожного працівника з його кількістю.
     * Попередній вміст файлу замінюється. Якщо записати файл не вдалося,
     * виводить повідомлення про помилку.
     *
     * @param company  компанія для збереження
     * @param fileName шлях до файлу
     */
    public static void saveCompany(Company company, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, StandardCharsets.UTF_8))) {
            writer.write(COMPANY_TYPE + Employee.SEPARATOR + company.getName());
            writer.newLine();
            for (Employee employee : company.getEmployees()) {
                writer.write(company.getQuantity(employee) + Employee.SEPARATOR + employee.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Помилка запису у файл " + fileName + ": " + e.getMessage());
            return;
        }
        System.out.println("Збережено компанію \"" + company.getName() + "\" у файл " + fileName
                + ", працівників: " + company.getEmployees().size() + ".");
    }

    /**
     * Зчитує працівників з файлу і повертає їх у новому списку.
     * Порожні рядки пропускаються. Рядок з некоректними даними
     * пропускається з повідомленням, решта рядків зчитується далі.
     * Якщо файлу немає, повертає порожній список.
     *
     * @param fileName шлях до файлу
     * @return список зчитаних працівників
     */
    public static List<Employee> load(String fileName) {
        List<Employee> employees = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()) {
            System.out.println("Файл " + fileName + " не знайдено, список порожній.");
            return employees;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    employees.add(parseLine(line));
                } catch (IllegalArgumentException e) {
                    System.out.println("Рядок " + lineNumber + " пропущено: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Помилка читання файлу " + fileName + ": " + e.getMessage());
        }
        System.out.println("Зчитано працівників з файлу " + fileName + ": " + employees.size() + ".");
        return employees;
    }

    /**
     * Записує всіх працівників у файл, по одному на рядок.
     * Попередній вміст файлу замінюється. Якщо записати файл не вдалося,
     * виводить повідомлення про помилку.
     *
     * @param employees список працівників для збереження
     * @param fileName  шлях до файлу
     */
    public static void save(List<Employee> employees, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, StandardCharsets.UTF_8))) {
            for (Employee employee : employees) {
                writer.write(employee.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Помилка запису у файл " + fileName + ": " + e.getMessage());
            return;
        }
        System.out.println("Збережено працівників у файл " + fileName + ": " + employees.size() + ".");
    }

    /**
     * Створює компанію з рядка у форматі {@code Company;Назва}.
     *
     * @param line рядок файлу
     * @return створена компанія
     * @throws IllegalArgumentException якщо рядок має інший формат або назва порожня
     */
    private static Company parseCompany(String line) {
        String[] parts = line.split(Employee.SEPARATOR, -1);
        if (parts.length != 2 || !parts[0].trim().equals(COMPANY_TYPE)) {
            throw new IllegalArgumentException("Перший рядок файлу має бути у форматі "
                    + COMPANY_TYPE + Employee.SEPARATOR + "Назва.");
        }
        return new Company(parts[1]);
    }

    /**
     * Розбирає рядок з кількістю і працівником та додає працівника до компанії.
     *
     * @param company компанія, до якої додається працівник
     * @param line    рядок файлу: кількість, потім працівник у форматі {@link Employee#toFileLine()}
     * @throws IllegalArgumentException якщо кількість або дані працівника некоректні
     */
    private static void addEmployeeLine(Company company, String line) {
        String[] parts = line.split(Employee.SEPARATOR, 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Рядок має містити кількість і дані працівника.");
        }
        int quantity = parseInt(parts[0], "Кількість");
        company.addNewEmployee(parseLine(parts[1]), quantity);
    }

    /**
     * Створює працівника з одного рядка файлу. За першим полем
     * обирається клас, решта полів передається в його конструктор.
     *
     * @param line рядок файлу
     * @return створений працівник
     * @throws IllegalArgumentException якщо тип невідомий, кількість полів
     *                                  не відповідає типу або дані некоректні
     */
    private static Employee parseLine(String line) {
        String[] parts = line.split(Employee.SEPARATOR, -1);
        String type = parts[0].trim();

        switch (type) {
            case "Employee" -> {
                requireFieldCount(parts, 6);
                return new Employee(parts[1], parsePosition(parts[2]), parseInt(parts[3], "Вік"),
                        parseDouble(parts[4], "Зарплата"), parts[5]);
            }
            case "ContractEmployee" -> {
                requireFieldCount(parts, 7);
                return new ContractEmployee(parts[1], parsePosition(parts[2]), parseInt(parts[3], "Вік"),
                        parseDouble(parts[4], "Зарплата"), parts[5],
                        parseInt(parts[6], "Термін контракту"));
            }
            case "FullTimeEmployee" -> {
                requireFieldCount(parts, 7);
                return new FullTimeEmployee(parts[1], parsePosition(parts[2]), parseInt(parts[3], "Вік"),
                        parseDouble(parts[4], "Зарплата"), parts[5],
                        parseDouble(parts[6], "Річна премія"));
            }
            case "Intern" -> {
                requireFieldCount(parts, 8);
                return new Intern(parts[1], parsePosition(parts[2]), parseInt(parts[3], "Вік"),
                        parseDouble(parts[4], "Зарплата"), parts[5],
                        parseInt(parts[6], "Термін контракту"), parts[7]);
            }
            case "TeamLead" -> {
                requireFieldCount(parts, 8);
                return new TeamLead(parts[1], parsePosition(parts[2]), parseInt(parts[3], "Вік"),
                        parseDouble(parts[4], "Зарплата"), parts[5],
                        parseDouble(parts[6], "Річна премія"),
                        parseInt(parts[7], "Кількість людей у команді"));
            }
            default -> throw new IllegalArgumentException("Невідомий тип працівника \"" + type + "\".");
        }
    }

    /**
     * Перевіряє, що в рядку стільки полів, скільки потрібно для типу.
     *
     * @param parts    поля рядка
     * @param expected потрібна кількість полів разом з типом
     * @throws IllegalArgumentException якщо кількість полів інша
     */
    private static void requireFieldCount(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("Для типу " + parts[0].trim() + " потрібно " + expected
                    + " полів, а в рядку " + parts.length + ".");
        }
    }

    /**
     * Перетворює текст на посаду за назвою константи, наприклад DEVELOPER.
     *
     * @param value текст з файлу
     * @return посада
     * @throws IllegalArgumentException якщо такої посади немає
     */
    private static Position parsePosition(String value) {
        try {
            return Position.valueOf(value.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Невідома посада \"" + value + "\".");
        }
    }

    /**
     * Перетворює текст на ціле число.
     *
     * @param value     текст з файлу
     * @param fieldName назва поля для повідомлення про помилку
     * @return ціле число
     * @throws IllegalArgumentException якщо текст не є цілим числом
     */
    private static int parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле \"" + fieldName + "\" має бути цілим числом.");
        }
    }

    /**
     * Перетворює текст на дробове число.
     *
     * @param value     текст з файлу
     * @param fieldName назва поля для повідомлення про помилку
     * @return дробове число
     * @throws IllegalArgumentException якщо текст не є числом
     */
    private static double parseDouble(String value, String fieldName) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле \"" + fieldName + "\" має бути числом.");
        }
    }
}