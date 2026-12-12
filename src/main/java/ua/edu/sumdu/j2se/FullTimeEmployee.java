package ua.edu.sumdu.j2se;

import java.util.Objects;

/**
 * Штатний працівник. Крім даних {@link Employee}
 * має річну премію.
 */
public class FullTimeEmployee extends Employee {
    private double bonus;

    /**
     * Створює штатного працівника з перевіркою всіх параметрів.
     *
     * @param name     ім'я, не порожнє
     * @param position посада, не null
     * @param age      вік від 16 до 100
     * @param salary   зарплата, невід'ємне скінченне число
     * @param email    email у форматі name@domain.com
     * @param bonus    річна премія, невід'ємне скінченне число
     * @throws InvalidFieldValueException якщо хоча б один параметр некоректний
     */
    public FullTimeEmployee(String name, Position position, int age, double salary, String email,
                            double bonus) {
        super(name, position, age, salary, email);
        this.bonus = requireBonus(bonus);
    }

    /**
     * Повертає річну премію.
     *
     * @return річна премія
     */
    public double getBonus() {
        return bonus;
    }

    /**
     * Встановлює річну премію.
     *
     * @param bonus нова річна премія, невід'ємне скінченне число
     * @throws InvalidFieldValueException якщо премія від'ємна, NaN або нескінченна
     */
    public void setBonus(double bonus) {
        this.bonus = requireBonus(bonus);
    }

    /**
     * Повертає рядок для збереження у файл: дані {@link Employee}
     * і річну премію.
     *
     * @return рядок для запису у файл
     */
    @Override
    public String toFileLine() {
        return super.toFileLine() + SEPARATOR + bonus;
    }

    /**
     * Повертає текстове представлення штатного працівника з UUID і всіма полями.
     *
     * @return рядок з даними працівника
     */
    @Override
    public String toString() {
        return "FullTimeEmployee{" +
                "uuid=" + getUuid() +
                ", name='" + getName() + '\'' +
                ", position=" + getPosition().getTitle() +
                ", age=" + getAge() +
                ", salary=" + getSalary() +
                ", email='" + getEmail() + '\'' +
                ", bonus=" + bonus +
                '}';
    }

    /**
     * Порівнює штатних працівників за всіма полями.
     *
     * @param o об'єкт для порівняння
     * @return true, якщо об'єкт є штатним працівником з такими самими даними
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FullTimeEmployee that = (FullTimeEmployee) o;
        return Double.compare(bonus, that.bonus) == 0;
    }

    /**
     * Обчислює хеш-код за всіма полями, узгоджено з {@link #equals(Object)}.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), bonus);
    }

    /**
     * Перевіряє, що премія є невід'ємним скінченним числом.
     *
     * @param bonus премія для перевірки
     * @return та сама премія
     * @throws InvalidFieldValueException якщо премія від'ємна, NaN або нескінченна
     */
    private static double requireBonus(double bonus) {
        if (!Double.isFinite(bonus) || bonus < 0) {
            throw new InvalidFieldValueException("Премія має бути невід'ємним числом.");
        }
        return bonus;
    }
}