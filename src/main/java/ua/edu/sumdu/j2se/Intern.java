package ua.edu.sumdu.j2se;

import java.util.Objects;

/**
 * Стажист. Працює за контрактом на час стажування, тому крім даних
 * {@link ContractEmployee} має навчальний заклад, у якому навчається.
 */
public class Intern extends ContractEmployee {
    private String university;

    /**
     * Створює стажиста з перевіркою всіх параметрів.
     *
     * @param name           ім'я, не порожнє
     * @param position       посада, не null
     * @param age            вік від 16 до 100
     * @param salary         зарплата, невід'ємне скінченне число
     * @param email          email у форматі name@domain.com
     * @param contractMonths термін контракту в місяцях, додатне число
     * @param university     навчальний заклад, не порожній
     * @throws InvalidFieldValueException якщо хоча б один параметр некоректний
     */
    public Intern(String name, Position position, int age, double salary, String email,
                  int contractMonths, String university) {
        super(name, position, age, salary, email, contractMonths);
        this.university = requireUniversity(university);
    }

    /**
     * Повертає навчальний заклад стажиста.
     *
     * @return навчальний заклад
     */
    public String getUniversity() {
        return university;
    }

    /**
     * Встановлює навчальний заклад стажиста.
     *
     * @param university новий навчальний заклад, не порожній
     * @throws InvalidFieldValueException якщо навчальний заклад null або порожній
     */
    public void setUniversity(String university) {
        this.university = requireUniversity(university);
    }

    /**
     * Повертає рядок для збереження у файл: дані {@link ContractEmployee}
     * і навчальний заклад.
     *
     * @return рядок для запису у файл
     */
    @Override
    public String toFileLine() {
        return super.toFileLine() + SEPARATOR + university;
    }

    /**
     * Повертає текстове представлення стажиста з UUID і всіма полями.
     *
     * @return рядок з даними стажиста
     */
    @Override
    public String toString() {
        return "Intern{" +
                "uuid=" + getUuid() +
                ", name='" + getName() + '\'' +
                ", position=" + getPosition().getTitle() +
                ", age=" + getAge() +
                ", salary=" + getSalary() +
                ", email='" + getEmail() + '\'' +
                ", contractMonths=" + getContractMonths() +
                ", university='" + university + '\'' +
                '}';
    }

    /**
     * Порівнює стажистів за всіма полями.
     *
     * @param o об'єкт для порівняння
     * @return true, якщо об'єкт є стажистом з такими самими даними
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Intern intern = (Intern) o;
        return Objects.equals(university, intern.university);
    }

    /**
     * Обчислює хеш-код за всіма полями, узгоджено з {@link #equals(Object)}.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), university);
    }

    /**
     * Перевіряє, що навчальний заклад не null і не порожній.
     *
     * @param university навчальний заклад для перевірки
     * @return навчальний заклад без пробілів по краях
     * @throws InvalidFieldValueException якщо навчальний заклад null або порожній
     */
    private static String requireUniversity(String university) {
        if (university == null || university.isBlank()) {
            throw new InvalidFieldValueException("Поле \"Навчальний заклад\" не може бути порожнім.");
        }
        return university.trim();
    }
}