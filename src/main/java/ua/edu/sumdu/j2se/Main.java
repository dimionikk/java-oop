package ua.edu.sumdu.j2se;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Консольний драйвер програми: головне меню для пошуку, створення працівників
 * і виведення їх списку. Під час пошуку користувач обирає критерій пошуку,
 * під час створення — тип працівника; з обох підменю можна повернутися
 * до головного меню.
 * Усі працівники зберігаються в одному списку типу {@link Employee}.
 * Під час запуску список зчитується з файлу, під час виходу записується назад.
 */
public class Main {
    private static final String FILE_NAME = "input.txt";

    /**
     * Точка входу. Виводить інформаційну шапку, зчитує працівників з файлу
     * і показує меню, доки користувач не обере вихід.
     * Перед завершенням записує всіх працівників у файл.
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        printHeader();

        Scanner scanner = new Scanner(System.in);
        List<Employee> employees = EmployeeFileStorage.load(FILE_NAME);

        while (true) {
            System.out.println();
            System.out.println("1 - Пошук працівника");
            System.out.println("2 - Створити працівника");
            System.out.println("3 - Вивести всіх працівників");
            System.out.println("0 - Вихід");
            int choice = readInt(scanner, "Ваш вибір: ");

            switch (choice) {
                case 1 -> showSearchMenu(scanner, employees);
                case 2 -> showCreateMenu(scanner, employees);
                case 3 -> printEmployees(employees);
                case 0 -> {
                    EmployeeFileStorage.save(employees, FILE_NAME);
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
        System.out.println("Практична робота №9");
        System.out.println("Тема: Ієрархія успадкування, робота з файлами для зберігання інформації");
        System.out.println("Варіант: 4 (облік працівників)");
        System.out.println("Виконав: студент гр. ІН-41/2 Образцов Д.Є.");
        System.out.println("==================================================");
    }

    /**
     * Показує меню вибору типу працівника і створює працівника обраного типу.
     * Пункт 0 повертає до головного меню без створення об'єкта.
     *
     * @param scanner   джерело введення
     * @param employees список, до якого додається працівник
     */
    private static void showCreateMenu(Scanner scanner, List<Employee> employees) {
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
            case 1 -> createEmployee(scanner, employees);
            case 2 -> createContractEmployee(scanner, employees);
            case 3 -> createFullTimeEmployee(scanner, employees);
            case 4 -> createIntern(scanner, employees);
            case 5 -> createTeamLead(scanner, employees);
            case 0 -> System.out.println("Повернення до головного меню.");
            default -> System.out.println("Немає такого типу працівника.");
        }
    }

    /**
     * Зчитує дані працівника з клавіатури і додає його до списку.
     * Якщо дані не проходять перевірку в {@link Employee},
     * виводить повідомлення про помилку і нічого не додає.
     *
     * @param scanner   джерело введення
     * @param employees список, до якого додається працівник
     */
    private static void createEmployee(Scanner scanner, List<Employee> employees) {
        String name = readText(scanner, "  Ім'я: ");
        Position position = readPosition(scanner);
        int age = readInt(scanner, "  Вік: ");
        double salary = readDouble(scanner, "  Зарплата: ");
        String email = readText(scanner, "  Email: ");

        try {
            employees.add(new Employee(name, position, age, salary, email));
            System.out.println("Працівника додано.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зчитує дані працівника за контрактом з клавіатури і додає його до списку.
     * Якщо дані не проходять перевірку в {@link ContractEmployee},
     * виводить повідомлення про помилку і нічого не додає.
     *
     * @param scanner   джерело введення
     * @param employees список, до якого додається працівник
     */
    private static void createContractEmployee(Scanner scanner, List<Employee> employees) {
        String name = readText(scanner, "  Ім'я: ");
        Position position = readPosition(scanner);
        int age = readInt(scanner, "  Вік: ");
        double salary = readDouble(scanner, "  Зарплата: ");
        String email = readText(scanner, "  Email: ");
        int contractMonths = readInt(scanner, "  Термін контракту (місяців): ");

        try {
            employees.add(new ContractEmployee(name, position, age, salary, email, contractMonths));
            System.out.println("Працівника за контрактом додано.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зчитує дані штатного працівника з клавіатури і додає його до списку.
     * Якщо дані не проходять перевірку в {@link FullTimeEmployee},
     * виводить повідомлення про помилку і нічого не додає.
     *
     * @param scanner   джерело введення
     * @param employees список, до якого додається працівник
     */
    private static void createFullTimeEmployee(Scanner scanner, List<Employee> employees) {
        String name = readText(scanner, "  Ім'я: ");
        Position position = readPosition(scanner);
        int age = readInt(scanner, "  Вік: ");
        double salary = readDouble(scanner, "  Зарплата: ");
        String email = readText(scanner, "  Email: ");
        double bonus = readDouble(scanner, "  Річна премія: ");

        try {
            employees.add(new FullTimeEmployee(name, position, age, salary, email, bonus));
            System.out.println("Штатного працівника додано.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зчитує дані стажиста з клавіатури і додає його до списку.
     * Якщо дані не проходять перевірку в {@link Intern},
     * виводить повідомлення про помилку і нічого не додає.
     *
     * @param scanner   джерело введення
     * @param employees список, до якого додається стажист
     */
    private static void createIntern(Scanner scanner, List<Employee> employees) {
        String name = readText(scanner, "  Ім'я: ");
        Position position = readPosition(scanner);
        int age = readInt(scanner, "  Вік: ");
        double salary = readDouble(scanner, "  Зарплата: ");
        String email = readText(scanner, "  Email: ");
        int contractMonths = readInt(scanner, "  Термін контракту (місяців): ");
        String university = readText(scanner, "  Навчальний заклад: ");

        try {
            employees.add(new Intern(name, position, age, salary, email, contractMonths, university));
            System.out.println("Стажиста додано.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зчитує дані тімліда з клавіатури і додає його до списку.
     * Якщо дані не проходять перевірку в {@link TeamLead},
     * виводить повідомлення про помилку і нічого не додає.
     *
     * @param scanner   джерело введення
     * @param employees список, до якого додається тімлід
     */
    private static void createTeamLead(Scanner scanner, List<Employee> employees) {
        String name = readText(scanner, "  Ім'я: ");
        Position position = readPosition(scanner);
        int age = readInt(scanner, "  Вік: ");
        double salary = readDouble(scanner, "  Зарплата: ");
        String email = readText(scanner, "  Email: ");
        double bonus = readDouble(scanner, "  Річна премія: ");
        int teamSize = readInt(scanner, "  Кількість людей у команді: ");

        try {
            employees.add(new TeamLead(name, position, age, salary, email, bonus, teamSize));
            System.out.println("Тімліда додано.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Виводить усіх працівників зі списку з порядковими номерами.
     *
     * @param employees список працівників
     */
    private static void printEmployees(List<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("Список порожній.");
            return;
        }
        for (int i = 0; i < employees.size(); i++) {
            System.out.println((i + 1) + ". " + employees.get(i));
        }
    }

    /**
     * Показує меню вибору критерію пошуку і виконує пошук за обраним критерієм.
     * Пункт 0 повертає до головного меню без пошуку.
     *
     * @param scanner   джерело введення
     * @param employees список працівників, у якому виконується пошук
     */
    private static void showSearchMenu(Scanner scanner, List<Employee> employees) {
        System.out.println();
        System.out.println("Критерій пошуку:");
        System.out.println("1 - За ім'ям");
        System.out.println("2 - За посадою");
        System.out.println("3 - За зарплатою");
        System.out.println("0 - Назад");
        int choice = readInt(scanner, "Ваш вибір: ");

        switch (choice) {
            case 1 -> searchByName(scanner, employees);
            case 2 -> searchByPosition(scanner, employees);
            case 3 -> searchBySalaryRange(scanner, employees);
            case 0 -> System.out.println("Повернення до головного меню.");
            default -> System.out.println("Немає такого критерію пошуку.");
        }
    }

    /**
     * Зчитує частину імені з клавіатури і виводить знайдених працівників.
     *
     * @param scanner   джерело введення
     * @param employees список працівників, у якому виконується пошук
     */
    private static void searchByName(Scanner scanner, List<Employee> employees) {
        String text = readText(scanner, "  Частина імені: ");
        printSearchResult(findByName(employees, text));
    }

    /**
     * Зчитує посаду з клавіатури і виводить знайдених працівників.
     *
     * @param scanner   джерело введення
     * @param employees список працівників, у якому виконується пошук
     */
    private static void searchByPosition(Scanner scanner, List<Employee> employees) {
        Position position = readPosition(scanner);
        printSearchResult(findByPosition(employees, position));
    }

    /**
     * Зчитує межі зарплати з клавіатури і виводить знайдених працівників.
     * Якщо нижня межа більша за верхню, виводить повідомлення про помилку
     * і не виконує пошук.
     *
     * @param scanner   джерело введення
     * @param employees список працівників, у якому виконується пошук
     */
    private static void searchBySalaryRange(Scanner scanner, List<Employee> employees) {
        double minSalary = readDouble(scanner, "  Зарплата від: ");
        double maxSalary = readDouble(scanner, "  Зарплата до: ");
        if (minSalary > maxSalary) {
            System.out.println("Помилка: нижня межа зарплати не може бути більшою за верхню.");
            return;
        }
        printSearchResult(findBySalaryRange(employees, minSalary, maxSalary));
    }

    /**
     * Виводить результат пошуку: кількість і список знайдених працівників
     * або повідомлення, що жоден працівник не відповідає умовам пошуку.
     *
     * @param found список знайдених працівників
     */
    private static void printSearchResult(List<Employee> found) {
        if (found.isEmpty()) {
            System.out.println("Жоден працівник не відповідає умовам пошуку.");
            return;
        }
        System.out.println("Знайдено працівників: " + found.size());
        printEmployees(found);
    }

    /**
     * Шукає працівників, ім'я яких містить заданий текст, без урахування регістру.
     * Список працівників не змінюється.
     *
     * @param employees список працівників
     * @param text      частина імені для пошуку
     * @return новий список знайдених працівників, порожній, якщо збігів немає
     */
    static List<Employee> findByName(List<Employee> employees, String text) {
        List<Employee> found = new ArrayList<>();
        String query = text.toLowerCase();
        for (Employee employee : employees) {
            if (employee.getName().toLowerCase().contains(query)) {
                found.add(employee);
            }
        }
        return found;
    }

    /**
     * Шукає працівників із заданою посадою.
     * Список працівників не змінюється.
     *
     * @param employees список працівників
     * @param position  посада для пошуку
     * @return новий список знайдених працівників, порожній, якщо збігів немає
     */
    static List<Employee> findByPosition(List<Employee> employees, Position position) {
        List<Employee> found = new ArrayList<>();
        for (Employee employee : employees) {
            if (employee.getPosition() == position) {
                found.add(employee);
            }
        }
        return found;
    }

    /**
     * Шукає працівників, зарплата яких лежить у заданому діапазоні включно з межами.
     * Список працівників не змінюється.
     *
     * @param employees список працівників
     * @param minSalary нижня межа зарплати
     * @param maxSalary верхня межа зарплати
     * @return новий список знайдених працівників, порожній, якщо збігів немає
     */
    static List<Employee> findBySalaryRange(List<Employee> employees, double minSalary, double maxSalary) {
        List<Employee> found = new ArrayList<>();
        for (Employee employee : employees) {
            double salary = employee.getSalary();
            if (salary >= minSalary && salary <= maxSalary) {
                found.add(employee);
            }
        }
        return found;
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