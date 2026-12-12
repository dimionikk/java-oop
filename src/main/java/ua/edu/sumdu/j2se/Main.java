package ua.edu.sumdu.j2se;

import java.io.IOException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

/**
 * Консольний драйвер програми: головне меню для пошуку, створення, модифікації і видалення працівників
 * та виведення їх списку, зокрема відсортованого. Під час пошуку і сортування користувач обирає критерій,
 * під час створення — тип працівника і кількість, під час модифікації — працівника і атрибут,
 * під час видалення — працівника; з усіх підменю можна повернутися до головного меню.
 * Усі працівники зберігаються в об'єкті {@link Company}, який зчитується з файлу
 * під час запуску і записується назад під час виходу.
 */
public class Main {
    private static final String FILE_NAME = "input.txt";

    /**
     * Точка входу. Виводить інформаційну шапку, зчитує компанію з файлу
     * і показує меню, доки користувач не обере вихід.
     * Перед завершенням записує компанію у файл.
     * Якщо компанію зчитати не вдалося, виводить причину і завершує роботу.
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        printHeader();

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
            System.out.println("4 - Вивести відсортованих працівників");
            System.out.println("5 - Модифікувати працівника");
            System.out.println("6 - Видалити працівника");
            System.out.println("0 - Вихід");
            int choice = readInt(scanner, "Ваш вибір: ");

            switch (choice) {
                case 1 -> showSearchMenu(scanner, company);
                case 2 -> showCreateMenu(scanner, company);
                case 3 -> printCompany(company);
                case 4 -> showSortMenu(scanner, company);
                case 5 -> modifyEmployee(scanner, company);
                case 6 -> deleteEmployee(scanner, company);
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
        System.out.println("Практична робота №17");
        System.out.println("Тема: Модифікація та видалення елементів у колекціях");
        System.out.println("Варіант: 4 (облік працівників)");
        System.out.println("Виконав: студент гр. ІН-41/2 Образцов Д.Є.");
        System.out.println("==================================================");
    }

    /**
     * Показує меню вибору типу працівника і створює працівника обраного типу.
     * Пункт 0 повертає до головного меню без створення об'єкта.
     *
     * @param scanner джерело введення
     * @param company компанія, до якої додається працівник
     */
    private static void showCreateMenu(Scanner scanner, Company company) {
        System.out.println();
        System.out.println("Тип працівника:");
        System.out.println("1 - Працівник за контрактом");
        System.out.println("2 - Штатний працівник");
        System.out.println("3 - Стажист");
        System.out.println("4 - Тімлід");
        System.out.println("0 - Назад");
        int choice = readInt(scanner, "Ваш вибір: ");

        switch (choice) {
            case 1 -> createContractEmployee(scanner, company);
            case 2 -> createFullTimeEmployee(scanner, company);
            case 3 -> createIntern(scanner, company);
            case 4 -> createTeamLead(scanner, company);
            case 0 -> System.out.println("Повернення до головного меню.");
            default -> System.out.println("Немає такого типу працівника.");
        }
    }

    /**
     * Зчитує дані працівника за контрактом і кількість з клавіатури та додає його до компанії.
     * Якщо дані не проходять перевірку в {@link ContractEmployee} або кількість некоректна,
     * виводить повідомлення про помилку і нічого не додає.
     *
     * @param scanner джерело введення
     * @param company компанія, до якої додається працівник
     */
    private static void createContractEmployee(Scanner scanner, Company company) {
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
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зчитує дані штатного працівника і кількість з клавіатури та додає його до компанії.
     * Якщо дані не проходять перевірку в {@link FullTimeEmployee} або кількість некоректна,
     * виводить повідомлення про помилку і нічого не додає.
     *
     * @param scanner джерело введення
     * @param company компанія, до якої додається працівник
     */
    private static void createFullTimeEmployee(Scanner scanner, Company company) {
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
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зчитує дані стажиста і кількість з клавіатури та додає його до компанії.
     * Якщо дані не проходять перевірку в {@link Intern} або кількість некоректна,
     * виводить повідомлення про помилку і нічого не додає.
     *
     * @param scanner джерело введення
     * @param company компанія, до якої додається стажист
     */
    private static void createIntern(Scanner scanner, Company company) {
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
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Зчитує дані тімліда і кількість з клавіатури та додає його до компанії.
     * Якщо дані не проходять перевірку в {@link TeamLead} або кількість некоректна,
     * виводить повідомлення про помилку і нічого не додає.
     *
     * @param scanner джерело введення
     * @param company компанія, до якої додається тімлід
     */
    private static void createTeamLead(Scanner scanner, Company company) {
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
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка: " + e.getMessage());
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
     * Показує меню вибору критерію сортування і виводить працівників, відсортованих за обраним критерієм.
     * Пункт 0 повертає до головного меню без сортування.
     *
     * @param scanner джерело введення
     * @param company компанія, працівників якої треба вивести
     */
    private static void showSortMenu(Scanner scanner, Company company) {
        System.out.println();
        System.out.println("Критерій сортування:");
        System.out.println("1 - За ім'ям");
        System.out.println("2 - За віком");
        System.out.println("3 - За зарплатою");
        System.out.println("0 - Назад");
        int choice = readInt(scanner, "Ваш вибір: ");

        switch (choice) {
            case 1 -> printSortedCompany(company, Employee.BY_NAME, "за ім'ям");
            case 2 -> printSortedCompany(company, Employee.BY_AGE, "за віком");
            case 3 -> printSortedCompany(company, Employee.BY_SALARY, "за зарплатою");
            case 0 -> System.out.println("Повернення до головного меню.");
            default -> System.out.println("Немає такого критерію сортування.");
        }
    }

    /**
     * Виводить назву компанії і всіх її працівників з кількістю, відсортованих заданим компаратором.
     * Сортується копія списку, тому порядок працівників у компанії не змінюється.
     *
     * @param company    компанія для виведення
     * @param comparator компаратор, за яким сортуються працівники
     * @param criterion  опис критерію сортування для заголовка
     */
    private static void printSortedCompany(Company company, Comparator<Employee> comparator, String criterion) {
        List<Employee> employees = company.getEmployees();
        Collections.sort(employees, comparator);
        System.out.println("Компанія: " + company.getName() + " (відсортовано " + criterion + ")");
        printEmployees(company, employees);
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
     * Виводить список працівників з номерами і зчитує номер обраного.
     * Пункт 0 повертає до головного меню без вибору.
     *
     * @param scanner джерело введення
     * @param company компанія, з якої обирається працівник
     * @return обраний працівник або null, якщо список порожній, обрано 0 або номера немає у списку
     */
    private static Employee chooseEmployee(Scanner scanner, Company company) {
        List<Employee> employees = company.getEmployees();
        if (employees.isEmpty()) {
            System.out.println("Список порожній.");
            return null;
        }
        printEmployees(company, employees);
        int number = readInt(scanner, "Номер працівника (0 - назад): ");
        if (number == 0) {
            System.out.println("Повернення до головного меню.");
            return null;
        }
        if (number < 1 || number > employees.size()) {
            System.out.println("Працівника з таким номером не знайдено.");
            return null;
        }
        return employees.get(number - 1);
    }

    /**
     * Дає обрати працівника і атрибут, зчитує нове значення і змінює працівника
     * через {@link Company#update(Employee, Employee)}. Нове значення записується в копію працівника,
     * тому при некоректному значенні працівник у компанії не змінюється.
     *
     * @param scanner джерело введення
     * @param company компанія, у якій змінюється працівник
     */
    private static void modifyEmployee(Scanner scanner, Company company) {
        Employee existing = chooseEmployee(scanner, company);
        if (existing == null) {
            return;
        }
        Employee updated = existing.clone();
        try {
            if (!changeAttribute(scanner, updated)) {
                return;
            }
            if (company.update(existing, updated)) {
                System.out.println("Працівника змінено:");
                System.out.println(updated + ", кількість: " + company.getQuantity(updated));
            } else {
                System.out.println("Працівника не знайдено.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    /**
     * Показує атрибути працівника з урахуванням його типу, зчитує номер атрибута і нове значення
     * та записує його через сетер. Пункт 0 повертає до головного меню без змін.
     *
     * @param scanner  джерело введення
     * @param employee працівник, атрибут якого змінюється
     * @return true, якщо атрибут змінено, false, якщо обрано 0 або такого атрибута немає
     * @throws InvalidFieldValueException якщо нове значення не проходить перевірку в сетері
     */
    private static boolean changeAttribute(Scanner scanner, Employee employee) {
        System.out.println();
        System.out.println("Атрибут для зміни:");
        System.out.println("1 - Ім'я");
        System.out.println("2 - Посада");
        System.out.println("3 - Вік");
        System.out.println("4 - Зарплата");
        System.out.println("5 - Email");
        if (employee instanceof ContractEmployee) {
            System.out.println("6 - Термін контракту (місяців)");
        }
        if (employee instanceof FullTimeEmployee) {
            System.out.println("6 - Річна премія");
        }
        if (employee instanceof Intern) {
            System.out.println("7 - Навчальний заклад");
        }
        if (employee instanceof TeamLead) {
            System.out.println("7 - Кількість людей у команді");
        }
        System.out.println("0 - Назад");
        int choice = readInt(scanner, "Ваш вибір: ");

        if (choice == 1) {
            employee.setName(readText(scanner, "  Нове ім'я: "));
        } else if (choice == 2) {
            employee.setPosition(readPosition(scanner));
        } else if (choice == 3) {
            employee.setAge(readInt(scanner, "  Новий вік: "));
        } else if (choice == 4) {
            employee.setSalary(readDouble(scanner, "  Нова зарплата: "));
        } else if (choice == 5) {
            employee.setEmail(readText(scanner, "  Новий email: "));
        } else if (choice == 6 && employee instanceof ContractEmployee contractEmployee) {
            contractEmployee.setContractMonths(readInt(scanner, "  Новий термін контракту (місяців): "));
        } else if (choice == 6 && employee instanceof FullTimeEmployee fullTimeEmployee) {
            fullTimeEmployee.setBonus(readDouble(scanner, "  Нова річна премія: "));
        } else if (choice == 7 && employee instanceof Intern intern) {
            intern.setUniversity(readText(scanner, "  Новий навчальний заклад: "));
        } else if (choice == 7 && employee instanceof TeamLead teamLead) {
            teamLead.setTeamSize(readInt(scanner, "  Нова кількість людей у команді: "));
        } else if (choice == 0) {
            System.out.println("Повернення до головного меню.");
            return false;
        } else {
            System.out.println("Немає такого атрибута.");
            return false;
        }
        return true;
    }

    /**
     * Дає обрати працівника і видаляє його з компанії через {@link Company#delete(Employee)}
     * разом з його кількістю.
     *
     * @param scanner джерело введення
     * @param company компанія, з якої видаляється працівник
     */
    private static void deleteEmployee(Scanner scanner, Company company) {
        Employee existing = chooseEmployee(scanner, company);
        if (existing == null) {
            return;
        }
        if (company.delete(existing)) {
            System.out.println("Працівника видалено.");
        } else {
            System.out.println("Працівника не знайдено.");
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
        System.out.println("4 - За UUID");
        System.out.println("0 - Назад");
        int choice = readInt(scanner, "Ваш вибір: ");

        switch (choice) {
            case 1 -> searchByName(scanner, company);
            case 2 -> searchByPosition(scanner, company);
            case 3 -> searchBySalaryRange(scanner, company);
            case 4 -> searchByUuid(scanner, company);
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
     * Зчитує UUID з клавіатури і виводить знайденого працівника
     * або повідомлення, що працівника не знайдено.
     * Якщо рядок не є коректним UUID, виводить повідомлення про помилку
     * і не виконує пошук.
     *
     * @param scanner джерело введення
     * @param company компанія, у якій виконується пошук
     */
    private static void searchByUuid(Scanner scanner, Company company) {
        String text = readText(scanner, "  UUID: ");
        UUID uuid;
        try {
            uuid = UUID.fromString(text);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: некоректний формат UUID.");
            return;
        }
        Employee employee = company.findByUuid(uuid);
        if (employee == null) {
            System.out.println("Працівника з таким UUID не знайдено.");
            return;
        }
        System.out.println("Знайдено працівника:");
        System.out.println(employee + ", кількість: " + company.getQuantity(employee));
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