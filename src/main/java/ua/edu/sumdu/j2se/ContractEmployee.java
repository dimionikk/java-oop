package ua.edu.sumdu.j2se;

import java.util.Objects;

/**
 * Працівник за контрактом. Крім даних {@link Employee}
 * має термін контракту в місяцях.
 */
public class ContractEmployee extends Employee {
    private int contractMonths;

    /**
     * Створює працівника за контрактом з перевіркою всіх параметрів.
     *
     * @param name           ім'я, не порожнє
     * @param position       посада, не null
     * @param age            вік від 16 до 100
     * @param salary         зарплата, невід'ємне скінченне число
     * @param email          email у форматі name@domain.com
     * @param contractMonths термін контракту в місяцях, додатне число
     * @throws InvalidFieldValueException якщо хоча б один параметр некоректний
     */
    public ContractEmployee(String name, Position position, int age, double salary, String email,
                            int contractMonths) {
        super(name, position, age, salary, email);
        this.contractMonths = requireContractMonths(contractMonths);
    }

    /**
     * Повертає термін контракту.
     *
     * @return термін контракту в місяцях
     */
    public int getContractMonths() {
        return contractMonths;
    }

    /**
     * Встановлює термін контракту.
     *
     * @param contractMonths новий термін контракту в місяцях, додатне число
     * @throws InvalidFieldValueException якщо термін не додатний
     */
    public void setContractMonths(int contractMonths) {
        this.contractMonths = requireContractMonths(contractMonths);
    }

    /**
     * Повертає рядок для збереження у файл: дані {@link Employee}
     * і термін контракту.
     *
     * @return рядок для запису у файл
     */
    @Override
    public String toFileLine() {
        return super.toFileLine() + SEPARATOR + contractMonths;
    }

    /**
     * Повертає текстове представлення працівника за контрактом з UUID і всіма полями.
     *
     * @return рядок з даними працівника
     */
    @Override
    public String toString() {
        return "ContractEmployee{" +
                "uuid=" + getUuid() +
                ", name='" + getName() + '\'' +
                ", position=" + getPosition().getTitle() +
                ", age=" + getAge() +
                ", salary=" + getSalary() +
                ", email='" + getEmail() + '\'' +
                ", contractMonths=" + contractMonths +
                '}';
    }

    /**
     * Порівнює працівників за контрактом за всіма полями.
     *
     * @param o об'єкт для порівняння
     * @return true, якщо об'єкт є працівником за контрактом з такими самими даними
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ContractEmployee that = (ContractEmployee) o;
        return contractMonths == that.contractMonths;
    }

    /**
     * Обчислює хеш-код за всіма полями, узгоджено з {@link #equals(Object)}.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), contractMonths);
    }

    /**
     * Перевіряє, що термін контракту є додатним числом.
     *
     * @param contractMonths термін для перевірки
     * @return той самий термін
     * @throws InvalidFieldValueException якщо термін не додатний
     */
    private static int requireContractMonths(int contractMonths) {
        if (contractMonths <= 0) {
            throw new InvalidFieldValueException("Термін контракту має бути додатним числом.");
        }
        return contractMonths;
    }
}