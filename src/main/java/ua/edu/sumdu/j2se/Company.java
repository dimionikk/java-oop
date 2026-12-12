package ua.edu.sumdu.j2se;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Компанія з назвою і колекцією працівників.
 * Для кожного працівника зберігається кількість однакових записів:
 * кількість працівника з індексом i лежить у списку кількостей під тим самим індексом.
 * Працівники додаються, змінюються і видаляються лише через методи компанії:
 * {@link #addNewEmployee(Employee, int)}, {@link #update(Employee, Employee)}
 * і {@link #delete(Employee)}.
 */
public class Company {
    private String name;
    private final List<Employee> employees = new ArrayList<>();
    private final List<Integer> quantities = new ArrayList<>();

    /**
     * Створює компанію без працівників.
     *
     * @param name назва компанії, не порожня
     * @throws InvalidFieldValueException якщо назва null або порожня
     */
    public Company(String name) {
        this.name = requireName(name);
    }

    /**
     * Повертає назву компанії.
     *
     * @return назва
     */
    public String getName() {
        return name;
    }

    /**
     * Встановлює назву компанії.
     *
     * @param name нова назва, не порожня
     * @throws InvalidFieldValueException якщо назва null або порожня
     */
    public void setName(String name) {
        this.name = requireName(name);
    }

    /**
     * Додає працівника до компанії. Якщо такий самий працівник
     * (за {@link Employee#equals(Object)}) уже є, новий запис не створюється,
     * а його кількість збільшується на задану.
     *
     * @param emp      працівник, не null
     * @param quantity кількість, додатне число
     * @throws IllegalArgumentException   якщо працівник null
     * @throws InvalidFieldValueException якщо кількість не додатна
     */
    public void addNewEmployee(Employee emp, int quantity) {
        if (emp == null) {
            throw new IllegalArgumentException("Працівник має бути заданий.");
        }
        if (quantity <= 0) {
            throw new InvalidFieldValueException("Кількість має бути додатним числом.");
        }
        int index = employees.indexOf(emp);
        if (index == -1) {
            employees.add(emp);
            quantities.add(quantity);
        } else {
            quantities.set(index, quantities.get(index) + quantity);
        }
    }

    /**
     * Замінює наявного працівника новим. Наявний працівник шукається
     * за {@link Employee#equals(Object)}, його кількість зберігається.
     *
     * @param existingEmployee працівник, якого треба змінити
     * @param newEmployee      працівник з новими даними, не null
     * @throws IllegalArgumentException   якщо новий працівник null
     * @throws EmployeeNotFoundException  якщо працівника, якого треба змінити, немає в компанії
     * @throws DuplicateEmployeeException якщо такий самий працівник уже є в компанії окремим записом
     */
    public void update(Employee existingEmployee, Employee newEmployee) {
        if (newEmployee == null) {
            throw new IllegalArgumentException("Працівник має бути заданий.");
        }
        int index = employees.indexOf(existingEmployee);
        if (index == -1) {
            throw new EmployeeNotFoundException("Працівника не знайдено в компанії.");
        }
        int sameIndex = employees.indexOf(newEmployee);
        if (sameIndex != -1 && sameIndex != index) {
            throw new DuplicateEmployeeException("Такий працівник уже є в компанії.");
        }
        employees.set(index, newEmployee);
    }

    /**
     * Видаляє працівника з компанії разом з його кількістю.
     * Працівник шукається за {@link Employee#equals(Object)}.
     *
     * @param existingEmployee працівник, якого треба видалити
     * @throws EmployeeNotFoundException якщо працівника немає в компанії
     */
    public void delete(Employee existingEmployee) {
        int index = employees.indexOf(existingEmployee);
        if (index == -1) {
            throw new EmployeeNotFoundException("Працівника не знайдено в компанії.");
        }
        employees.remove(index);
        quantities.remove(index);
    }

    /**
     * Повертає кількість заданого працівника в компанії.
     *
     * @param emp працівник
     * @return кількість або 0, якщо такого працівника немає
     */
    public int getQuantity(Employee emp) {
        int index = employees.indexOf(emp);
        if (index == -1) {
            return 0;
        }
        return quantities.get(index);
    }

    /**
     * Повертає копію списку працівників. Зміна копії не впливає на компанію,
     * тому додати працівника можна лише через {@link #addNewEmployee(Employee, int)}.
     *
     * @return новий список працівників у порядку додавання
     */
    public List<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }

    /**
     * Шукає працівників, ім'я яких містить заданий текст, без урахування регістру.
     * Колекція компанії не змінюється.
     *
     * @param text частина імені для пошуку
     * @return новий список знайдених працівників, порожній, якщо збігів немає
     */
    public List<Employee> findByName(String text) {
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
     * Колекція компанії не змінюється.
     *
     * @param position посада для пошуку
     * @return новий список знайдених працівників, порожній, якщо збігів немає
     */
    public List<Employee> findByPosition(Position position) {
        List<Employee> found = new ArrayList<>();
        for (Employee employee : employees) {
            if (employee.getPosition() == position) {
                found.add(employee);
            }
        }
        return found;
    }

    /**
     * Шукає працівника за унікальним ідентифікатором UUID.
     * Колекція компанії не змінюється.
     *
     * @param uuid UUID працівника
     * @return знайдений працівник або null, якщо працівника з таким UUID немає
     */
    public Employee findByUuid(UUID uuid) {
        for (Employee employee : employees) {
            if (employee.getUuid().equals(uuid)) {
                return employee;
            }
        }
        return null;
    }

    /**
     * Шукає працівників, зарплата яких лежить у заданому діапазоні включно з межами.
     * Колекція компанії не змінюється.
     *
     * @param minSalary нижня межа зарплати
     * @param maxSalary верхня межа зарплати
     * @return новий список знайдених працівників, порожній, якщо збігів немає
     */
    public List<Employee> findBySalaryRange(double minSalary, double maxSalary) {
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
     * Повертає текстове представлення компанії з усіма полями.
     *
     * @return рядок з даними компанії
     */
    @Override
    public String toString() {
        return "Company{" +
                "name='" + name + '\'' +
                ", employees=" + employees +
                ", quantities=" + quantities +
                '}';
    }

    /**
     * Порівнює компанії за назвою, працівниками та їх кількістю.
     *
     * @param o об'єкт для порівняння
     * @return true, якщо об'єкт є компанією з такими самими даними
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Company company = (Company) o;
        return Objects.equals(name, company.name)
                && Objects.equals(employees, company.employees)
                && Objects.equals(quantities, company.quantities);
    }

    /**
     * Обчислює хеш-код за всіма полями, узгоджено з {@link #equals(Object)}.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, employees, quantities);
    }

    /**
     * Перевіряє, що назва не null і не порожня.
     *
     * @param name назва для перевірки
     * @return назва без пробілів по краях
     * @throws InvalidFieldValueException якщо назва null або порожня
     */
    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidFieldValueException("Поле \"Назва компанії\" не може бути порожнім.");
        }
        return name.trim();
    }
}