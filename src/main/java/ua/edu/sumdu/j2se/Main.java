package ua.edu.sumdu.j2se;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Консольний драйвер програми: головне меню для пошуку, створення працівників
 * і виведення їх списку. Під час пошуку користувач обирає критерій пошуку,
 * під час створення — тип працівника і кількість; з обох підменю можна повернутися
 * до головного меню.
 * Усі працівники зберігаються в об'єкті {@link Company}, який зчитується з файлу
 * під час запуску і записується назад під час виходу.
 * Кожен працівник, створений через меню, додатково зберігається в базі даних
 * через {@link DatabaseManager}.
 */
public class Main {
    private static final String FILE_NAME = "input.txt";

    /**
     * Точка входу. Виводить інформаційну шапку, зчитує параметри підключення до БД
     * і компанію з файлу, показує меню, доки користувач не обере вихід.
     * Перед завершенням записує компанію у файл.
     * Якщо шлях до конфігурації не передано або конфігурацію чи компанію
     * зчитати не вдалося, виводить причину і завершує роботу.
     *
     * @param args аргументи командного рядка: args[0] — шлях до файлу конфігурації БД
     */
    public static void main(String[] args) {
        printHeader();

        if (args.length == 0) {
            System.out.println("Не вказано шлях до файлу конфігурації БД в аргументах запуску.");
            System.out.println("Роботу завершено.");
            return;
        }

        DatabaseManager database;
        try {
            database = new DatabaseManager(args[0]);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Не вдалося зчитати конфігурацію БД з файлу " + args[0] + ": " + e.getMessage());
            System.out.println("Роботу завершено.");
            return;
        }

        Company company;
        try {
            company = EmployeeFileStorage.loadCompany(FILE_NAME);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Не вдалося зчитати компанію з файлу " + FILE_NAME + ": " + e.getMessage());
            System.out.println("Роботу завершено.");
            return;
        }

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println();
            System.out.println("1 - Пошук працівника");
            System.out.println("2 - Створити працівника");
            System.out.println("3 - Вивести всіх працівників");
            System.out.println("0 - Вихід");
            int choice = readInt(scanner, "Ваш вибір: ");

            switch (choice) {
                case 1 -> showSearchMenu(scanner, company);
                case 2 -> showCreateMenu(scanner, company, database);
                case 3 -> printCompany(company);
                case 0 -> {
                    EmployeeFileStorage.saveCompany(company, FILE_NAME);
                    System.out.println("Роботу завершено.");
                    return;
                }
                default -> System.out.println("Немає такого пункту меню.");
            }
        }
    }

    /**
     * Виводить інформаційну шапку програми: номер і тему роботи,
     * варіант і виконавця.
     */
    private static void printHeader() {
        System.out.println("==================================================");
        System.out.println("Практична робота №12");
        System.out.println("Тема: Збереження даних у базі даних (JDBC)");
        System.out.println("Варіант: 4 (облік працівників)");
        System.out.println("Виконав: студент гр. ІН-41/2 Образцов Д.Є.");
        System.out.println("==================================================");
    }

    /**
     * Показує меню вибору типу працівника і створює працівника обраного типу.
     * Пункт 0 повертає до головного меню без створення об'єкта.
     *
     * @param scanner  джерело введення
     * @param company  компанія, до якої додається працівник
     * @param database база даних, у якій зберігається створений працівник
     */
    private static void showCreateMenu(Scanner scanner, Company company, DatabaseManager database) {
        System.out.println();
        System.out.println("Тип працівника:");
        System.out.println("1 - Звичайний працівник");
        System.out.println("2 - Працівник за контрактом");
        System.out.println("3 - Штатний працівник");
        System.out.println("4 - Стажист");
        System.out.println("5 - Тімлід");
        System.out.println("0 - Назад");
        int choice = readInt(scanner, "Ваш вибір: ");

        switch (choice) {
            case 1 -> createEmployee(scanner, company, database);
            case 2 -> createContractEmployee(scanner, company, database);
            case 3 -> createFullTimeEmployee(scanner, company, database);
            case 4 -> createIntern(scanner, company, database);
            case 5 -> createTeamLead(scanner, company, database);
            case 0 -> System.out.println("Повернення до головного меню.");
            default -> System.out.println("Немає такого типу працівника.");
        }
    }

    /**
     * Зчитує дані працівника і кількість з клавіатури та додає працівника до компанії.
     * Якщо дані не проходять перевірку в {@link Employee} або кількість некоректна,
     * виводить повідомлення про помилку і нічого не додає.
     * Доданого працівника зберігає в базі даних.
     *
     * @param scanner  джерело введення
     * @param company  компанія, до якої додається працівник
     * @param database база даних, у якій зберігається працівник
     */
    private static void createEmployee(Scanner scanner, Company company, DatabaseManager database) {
        String name = readText(scanner, "  Ім'я: ");
        Position position = readPosition(scanner);
        int age = readInt(scanner, "  Вік: ");
        double salary = readDouble(scanner, "  Зарплата: ");
        String email = readText(scanner, "  Email: ");
        int quantity = readInt(scanner, "  Кількість: ");

        try {
            Employee employee = new Employee(name, position, age, salary, email);
            company.addNewEmployee(employee, quantity);
            System.out.println("Працівника додано. Кількість: " + company.getQuantity(employee) + ".");
            saveToDatabase(database, employee);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зчитує дані працівника за контрактом і кількість з клавіатури та додає його до компанії.
     * Якщо дані не проходять перевірку в {@link ContractEmployee} або кількість некоректна,
     * виводить повідомлення про помилку і нічого не додає.
     * Доданого працівника зберігає в базі даних.
     *
     * @param scanner  джерело введення
     * @param company  компанія, до якої додається працівник
     * @param database база даних, у якій зберігається працівник
     */
    private static void createContractEmployee(Scanner scanner, Company company, DatabaseManager database) {
        String name = readText(scanner, "  Ім'я: ");
        Position position = readPosition(scanner);
        int age = readInt(scanner, "  Вік: ");
        double salary = readDouble(scanner, "  Зарплата: ");
        String email = readText(scanner, "  Email: ");
        int contractMonths = readInt(scanner, "  Термін контракту (місяців): ");
        int quantity = readInt(scanner, "  Кількість: ");

        try {
            Employee employee = new ContractEmployee(name, position, age, salary, email, contractMonths);
            company.addNewEmployee(employee, quantity);
            System.out.println("Працівника за контрактом додано. Кількість: "
                    + company.getQuantity(employee) + ".");
            saveToDatabase(database, employee);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зчитує дані штатного працівника і кількість з клавіатури та додає його до компанії.
     * Якщо дані не проходять перевірку в {@link FullTimeEmployee} або кількість некоректна,
     * виводить повідомлення про помилку і нічого не додає.
     * Доданого працівника зберігає в базі даних.
     *
     * @param scanner  джерело введення
     * @param company  компанія, до якої додається працівник
     * @param database база даних, у якій зберігається працівник
     */
    private static void createFullTimeEmployee(Scanner scanner, Company company, DatabaseManager database) {
        String name = readText(scanner, "  Ім'я: ");
        Position position = readPosition(scanner);
        int age = readInt(scanner, "  Вік: ");
        double salary = readDouble(scanner, "  Зарплата: ");
        String email = readText(scanner, "  Email: ");
        double bonus = readDouble(scanner, "  Річна премія: ");
        int quantity = readInt(scanner, "  Кількість: ");

        try {
            Employee employee = new FullTimeEmployee(name, position, age, salary, email, bonus);
            company.addNewEmployee(employee, quantity);
            System.out.println("Штатного працівника додано. Кількість: "
                    + company.getQuantity(employee) + ".");
            saveToDatabase(database, employee);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зчитує дані стажиста і кількість з клавіатури та додає його до компанії.
     * Якщо дані не проходять перевірку в {@link Intern} або кількість некоректна,
     * виводить повідомлення про помилку і нічого не додає.
     * Доданого стажиста зберігає в базі даних.
     *
     * @param scanner  джерело введення
     * @param company  компанія, до якої додається стажист
     * @param database база даних, у якій зберігається стажист
     */
    private static void createIntern(Scanner scanner, Company company, DatabaseManager database) {
        String name = readText(scanner, "  Ім'я: ");
        Position position = readPosition(scanner);
        int age = readInt(scanner, "  Вік: ");
        double salary = readDouble(scanner, "  Зарплата: ");
        String email = readText(scanner, "  Email: ");
        int contractMonths = readInt(scanner, "  Термін контракту (місяців): ");
        String university = readText(scanner, "  Навчальний заклад: ");
        int quantity = readInt(scanner, "  Кількість: ");

        try {
            Employee employee = new Intern(name, position, age, salary, email, contractMonths, university);
            company.addNewEmployee(employee, quantity);
            System.out.println("Стажиста додано. Кількість: " + company.getQuantity(employee) + ".");
            saveToDatabase(database, employee);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зчитує дані тімліда і кількість з клавіатури та додає його до компанії.
     * Якщо дані не проходять перевірку в {@link TeamLead} або кількість некоректна,
     * виводить повідомлення про помилку і нічого не додає.
     * Доданого тімліда зберігає в базі даних.
     *
     * @param scanner  джерело введення
     * @param company  компанія, до якої додається тімлід
     * @param database база даних, у якій зберігається тімлід
     */
    private static void createTeamLead(Scanner scanner, Company company, DatabaseManager database) {
        String name = readText(scanner, "  Ім'я: ");
        Position position = readPosition(scanner);
        int age = readInt(scanner, "  Вік: ");
        double salary = readDouble(scanner, "  Зарплата: ");
        String email = readText(scanner, "  Email: ");
        double bonus = readDouble(scanner, "  Річна премія: ");
        int teamSize = readInt(scanner, "  Кількість людей у команді: ");
        int quantity = readInt(scanner, "  Кількість: ");

        try {
            Employee employee = new TeamLead(name, position, age, salary, email, bonus, teamSize);
            company.addNewEmployee(employee, quantity);
            System.out.println("Тімліда додано. Кількість: " + company.getQuantity(employee) + ".");
            saveToDatabase(database, employee);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зберігає працівника в базі даних. Якщо підключитися до БД або виконати
     * запит не вдалося, виводить причину; працівник при цьому лишається в компанії.
     *
     * @param database база даних, у якій зберігається працівник
     * @param employee працівник для збереження
     */
    private static void saveToDatabase(DatabaseManager database, Employee employee) {
        try {
            database.saveEmployee(employee);
            System.out.println("Працівника збережено в БД.");
        } catch (SQLException e) {
            System.out.println("Не вдалося зберегти працівника в БД: " + e.getMessage());
        }
    }

    /**
     * Виводить назву компанії і всіх її працівників з кількістю.
     *
     * @param company компанія для виведення
     */
    private static void printCompany(Company company) {
        System.out.println("Компанія: " + company.getName());
        printEmployees(company, company.getEmployees());
    }

    /**
     * Виводить працівників зі списку з порядковими номерами
     * і кількістю кожного з них у компанії.
     *
     * @param company   компанія, з якої береться кількість
     * @param employees список працівників для виведення
     */
    private static void printEmployees(Company company, List<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("Список порожній.");
            return;
        }
        for (int i = 0; i < employees.size(); i++) {
            Employee employee = employees.get(i);
            System.out.println((i + 1) + ". " + employee + ", кількість: " + company.getQuantity(employee));
        }
    }

    /**
     * Показує меню вибору критерію пошуку і виконує пошук за обраним критерієм.
     * Пункт 0 повертає до головного меню без пошуку.
     *
     * @param scanner джерело введення
     * @param company компанія, у якій виконується пошук
     */
    private static void showSearchMenu(Scanner scanner, Company company) {
        System.out.println();
        System.out.println("Критерій пошуку:");
        System.out.println("1 - За ім'ям");
        System.out.println("2 - За посадою");
        System.out.println("3 - За зарплатою");
        System.out.println("0 - Назад");
        int choice = readInt(scanner, "Ваш вибір: ");

        switch (choice) {
            case 1 -> searchByName(scanner, company);
            case 2 -> searchByPosition(scanner, company);
            case 3 -> searchBySalaryRange(scanner, company);
            case 0 -> System.out.println("Повернення до головного меню.");
            default -> System.out.println("Немає такого критерію пошуку.");
        }
    }

    /**
     * Зчитує частину імені з клавіатури і виводить знайдених працівників.
     *
     * @param scanner джерело введення
     * @param company компанія, у якій виконується пошук
     */
    private static void searchByName(Scanner scanner, Company company) {
        String text = readText(scanner, "  Частина імені: ");
        printSearchResult(company, company.findByName(text));
    }

    /**
     * Зчитує посаду з клавіатури і виводить знайдених працівників.
     *
     * @param scanner джерело введення
     * @param company компанія, у якій виконується пошук
     */
    private static void searchByPosition(Scanner scanner, Company company) {
        Position position = readPosition(scanner);
        printSearchResult(company, company.findByPosition(position));
    }

    /**
     * Зчитує межі зарплати з клавіатури і виводить знайдених працівників.
     * Якщо нижня межа більша за верхню, виводить повідомлення про помилку
     * і не виконує пошук.
     *
     * @param scanner джерело введення
     * @param company компанія, у якій виконується пошук
     */
    private static void searchBySalaryRange(Scanner scanner, Company company) {
        double minSalary = readDouble(scanner, "  Зарплата від: ");
        double maxSalary = readDouble(scanner, "  Зарплата до: ");
        if (minSalary > maxSalary) {
            System.out.println("Помилка: нижня межа зарплати не може бути більшою за верхню.");
            return;
        }
        printSearchResult(company, company.findBySalaryRange(minSalary, maxSalary));
    }

    /**
     * Виводить результат пошуку: кількість і список знайдених працівників
     * або повідомлення, що жоден працівник не відповідає умовам пошуку.
     *
     * @param company компанія, з якої береться кількість кожного працівника
     * @param found   список знайдених працівників
     */
    private static void printSearchResult(Company company, List<Employee> found) {
        if (found.isEmpty()) {
            System.out.println("Жоден працівник не відповідає умовам пошуку.");
            return;
        }
        System.out.println("Знайдено працівників: " + found.size());
        printEmployees(company, found);
    }

    /**
     * Зчитує непорожній рядок, повторюючи запит, доки рядок порожній
     * або містить роздільник полів файлу {@link Employee#SEPARATOR}.
     *
     * @param scanner джерело введення
     * @param prompt  текст запиту
     * @return введений рядок без пробілів по краях
     */
    private static String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("  Поле не може бути порожнім.");
            } else if (line.contains(Employee.SEPARATOR)) {
                System.out.println("  Поле не може містити символ \"" + Employee.SEPARATOR + "\".");
            } else {
                return line;
            }
        }
    }

    /**
     * Виводить список посад і зчитує номер обраної,
     * повторюючи запит, доки номер не потрапить у межі списку.
     *
     * @param scanner джерело введення
     * @return обрана посада
     */
    private static Position readPosition(Scanner scanner) {
        Position[] positions = Position.values();
        System.out.println("  Посада:");
        for (int i = 0; i < positions.length; i++) {
            System.out.println("    " + (i + 1) + " - " + positions[i].getTitle());
        }
        while (true) {
            int choice = readInt(scanner, "  Номер посади: ");
            if (choice >= 1 && choice <= positions.length) {
                return positions[choice - 1];
            }
            System.out.println("  Немає такої посади.");
        }
    }

    /**
     * Зчитує ціле число, повторюючи запит при нечисловому або порожньому введенні.
     *
     * @param scanner джерело введення
     * @param prompt  текст запиту
     * @return введене ціле число
     */
    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  Це не ціле число.");
            }
        }
    }

    /**
     * Зчитує дробове число (через кому або крапку),
     * повторюючи запит при нечисловому або порожньому введенні.
     *
     * @param scanner джерело введення
     * @param prompt  текст запиту
     * @return введене число
     */
    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("  Це не число.");
            }
        }
    }
}