package ua.edu.sumdu.j2se;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Абстрактний працівник з ім'ям, посадою, віком, зарплатою і email.
 * Кожен працівник має унікальний UUID, який створюється автоматично і не змінюється.
 * Об'єкти створюються лише через класи-нащадки.
 * Усі значення перевіряються в конструкторі та сетерах,
 * тому об'єкт не може містити некоректних даних.
 */
public abstract class Employee implements Comparable<Employee>, Identifiable, Cloneable {
    /** Роздільник полів у рядку файлу. */
    public static final String SEPARATOR = ";";

    /**
     * Порівнює працівників за ім'ям у порядку українського алфавіту.
     * Використовує природний порядок з {@link #compareTo(Employee)}.
     */
    public static final Comparator<Employee> BY_NAME = (o1, o2) -> o1.compareTo(o2);

    /**
     * Порівнює працівників за віком, від молодшого до старшого.
     */
    public static final Comparator<Employee> BY_AGE = (o1, o2) -> Integer.compare(o1.getAge(), o2.getAge());

    /**
     * Порівнює працівників за зарплатою, від меншої до більшої.
     */
    public static final Comparator<Employee> BY_SALARY =
            (o1, o2) -> Double.compare(o1.getSalary(), o2.getSalary());

    private static final int MIN_AGE = 16;
    private static final int MAX_AGE = 100;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final Collator NAME_COLLATOR = Collator.getInstance(Locale.of("uk", "UA"));

    private final UUID uuid;
    private String name;
    private Position position;
    private int age;
    private double salary;
    private String email;

    /**
     * Створює працівника з перевіркою всіх параметрів.
     * UUID генерується автоматично.
     *
     * @param name     ім'я, не порожнє
     * @param position посада, не null
     * @param age      вік від 16 до 100
     * @param salary   зарплата, невід'ємне скінченне число
     * @param email    email у форматі name@domain.com
     * @throws InvalidFieldValueException якщо хоча б один параметр некоректний
     */
    public Employee(String name, Position position, int age, double salary, String email) {
        this.uuid = UUID.randomUUID();
        this.name = requireText(name, "Ім'я");
        this.position = requirePosition(position);
        this.age = requireAge(age);
        this.salary = requireSalary(salary);
        this.email = requireEmail(email);
    }

    /**
     * Повертає унікальний ідентифікатор працівника.
     *
     * @return UUID працівника
     */
    @Override
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Повертає ім'я працівника.
     *
     * @return ім'я
     */
    public String getName() {
        return name;
    }

    /**
     * Встановлює ім'я працівника.
     *
     * @param name нове ім'я, не порожнє
     * @throws InvalidFieldValueException якщо ім'я null або порожнє
     */
    public void setName(String name) {
        this.name = requireText(name, "Ім'я");
    }

    /**
     * Повертає посаду працівника.
     *
     * @return посада
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Встановлює посаду працівника.
     *
     * @param position нова посада, не null
     * @throws InvalidFieldValueException якщо посада null
     */
    public void setPosition(Position position) {
        this.position = requirePosition(position);
    }

    /**
     * Повертає вік працівника.
     *
     * @return вік
     */
    public int getAge() {
        return age;
    }

    /**
     * Встановлює вік працівника.
     *
     * @param age новий вік від 16 до 100
     * @throws InvalidFieldValueException якщо вік поза межами
     */
    public void setAge(int age) {
        this.age = requireAge(age);
    }

    /**
     * Повертає зарплату працівника.
     *
     * @return зарплата
     */
    public double getSalary() {
        return salary;
    }

    /**
     * Встановлює зарплату працівника.
     *
     * @param salary нова зарплата, невід'ємне скінченне число
     * @throws InvalidFieldValueException якщо зарплата від'ємна, NaN або нескінченна
     */
    public void setSalary(double salary) {
        this.salary = requireSalary(salary);
    }

    /**
     * Повертає email працівника.
     *
     * @return email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Встановлює email працівника.
     *
     * @param email новий email у форматі name@domain.com
     * @throws InvalidFieldValueException якщо email порожній або має неправильний формат
     */
    public void setEmail(String email) {
        this.email = requireEmail(email);
    }

    /**
     * Повертає рядок для збереження у файл: назву класу і значення всіх полів
     * через {@link #SEPARATOR} у порядку параметрів конструктора.
     * Похідні класи дописують до цього рядка свої поля.
     *
     * @return рядок для запису у файл
     */
    public String toFileLine() {
        return getClass().getSimpleName() +
                SEPARATOR + name +
                SEPARATOR + position.name() +
                SEPARATOR + age +
                SEPARATOR + salary +
                SEPARATOR + email;
    }

    /**
     * Створює копію працівника того самого класу з такими самими даними і тим самим UUID.
     * Поля працівника є числами або незмінними об'єктами (String, UUID, enum),
     * тому зміна копії не впливає на оригінал.
     *
     * @return копія працівника
     */
    @Override
    public Employee clone() {
        try {
            return (Employee) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Порівнює працівників за ім'ям у порядку українського алфавіту.
     * Використовується для сортування через {@link java.util.Collections#sort(java.util.List)}.
     *
     * @param other працівник для порівняння
     * @return від'ємне число, якщо ім'я цього працівника йде раніше за абеткою,
     *         нуль, якщо імена однакові, і додатне число, якщо пізніше
     */
    @Override
    public int compareTo(Employee other) {
        return NAME_COLLATOR.compare(name, other.name);
    }

    /**
     * Повертає текстове представлення працівника з UUID і всіма полями.
     *
     * @return рядок з даними працівника
     */
    @Override
    public String toString() {
        return "Employee{" +
                "uuid=" + uuid +
                ", name='" + name + '\'' +
                ", position=" + position.getTitle() +
                ", age=" + age +
                ", salary=" + salary +
                ", email='" + email + '\'' +
                '}';
    }

    /**
     * Порівнює працівників за всіма полями, крім UUID.
     * UUID не враховується, бо в кожного нового об'єкта він інший,
     * а однакові працівники мають вважатися рівними.
     *
     * @param o об'єкт для порівняння
     * @return true, якщо об'єкт є працівником з такими самими даними
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return age == employee.age
                && Double.compare(salary, employee.salary) == 0
                && Objects.equals(name, employee.name)
                && Objects.equals(position, employee.position)
                && Objects.equals(email, employee.email);
    }

    /**
     * Обчислює хеш-код за всіма полями, крім UUID, узгоджено з {@link #equals(Object)}.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, position, age, salary, email);
    }

    /**
     * Перевіряє, що рядок не null і не порожній.
     *
     * @param value     рядок для перевірки
     * @param fieldName назва поля для повідомлення про помилку
     * @return рядок без пробілів по краях
     * @throws InvalidFieldValueException якщо рядок null або порожній
     */
    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidFieldValueException("Поле \"" + fieldName + "\" не може бути порожнім.");
        }
        return value.trim();
    }

    /**
     * Перевіряє, що посада задана.
     *
     * @param position посада для перевірки
     * @return та сама посада
     * @throws InvalidFieldValueException якщо посада null
     */
    private static Position requirePosition(Position position) {
        if (position == null) {
            throw new InvalidFieldValueException("Посада має бути задана.");
        }
        return position;
    }

    /**
     * Перевіряє, що вік у допустимих межах.
     *
     * @param age вік для перевірки
     * @return той самий вік
     * @throws InvalidFieldValueException якщо вік менший за 16 або більший за 100
     */
    private static int requireAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new InvalidFieldValueException("Вік має бути від " + MIN_AGE + " до " + MAX_AGE + ".");
        }
        return age;
    }

    /**
     * Перевіряє, що зарплата є невід'ємним скінченним числом.
     *
     * @param salary зарплата для перевірки
     * @return та сама зарплата
     * @throws InvalidFieldValueException якщо зарплата від'ємна, NaN або нескінченна
     */
    private static double requireSalary(double salary) {
        if (!Double.isFinite(salary) || salary < 0) {
            throw new InvalidFieldValueException("Зарплата має бути невід'ємним числом.");
        }
        return salary;
    }

    /**
     * Перевіряє, що email не порожній і має формат name@domain.com.
     *
     * @param email email для перевірки
     * @return email без пробілів по краях
     * @throws InvalidFieldValueException якщо email порожній або має неправильний формат
     */
    private static String requireEmail(String email) {
        String value = requireText(email, "Email");
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new InvalidFieldValueException("Email має бути у форматі name@domain.com.");
        }
        return value;
    }
}