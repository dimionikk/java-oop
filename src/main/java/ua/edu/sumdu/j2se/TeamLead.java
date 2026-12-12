package ua.edu.sumdu.j2se;

import java.util.Objects;

/**
 * Тімлід. Штатний працівник, який керує командою, тому крім даних
 * {@link FullTimeEmployee} має кількість людей у команді.
 */
public class TeamLead extends FullTimeEmployee {
    private int teamSize;

    /**
     * Створює тімліда з перевіркою всіх параметрів.
     *
     * @param name     ім'я, не порожнє
     * @param position посада, не null
     * @param age      вік від 16 до 100
     * @param salary   зарплата, невід'ємне скінченне число
     * @param email    email у форматі name@domain.com
     * @param bonus    річна премія, невід'ємне скінченне число
     * @param teamSize кількість людей у команді, додатне число
     * @throws InvalidFieldValueException якщо хоча б один параметр некоректний
     */
    public TeamLead(String name, Position position, int age, double salary, String email,
                    double bonus, int teamSize) {
        super(name, position, age, salary, email, bonus);
        this.teamSize = requireTeamSize(teamSize);
    }

    /**
     * Повертає кількість людей у команді.
     *
     * @return кількість людей у команді
     */
    public int getTeamSize() {
        return teamSize;
    }

    /**
     * Встановлює кількість людей у команді.
     *
     * @param teamSize нова кількість людей у команді, додатне число
     * @throws InvalidFieldValueException якщо кількість не додатна
     */
    public void setTeamSize(int teamSize) {
        this.teamSize = requireTeamSize(teamSize);
    }

    /**
     * Повертає рядок для збереження у файл: дані {@link FullTimeEmployee}
     * і кількість людей у команді.
     *
     * @return рядок для запису у файл
     */
    @Override
    public String toFileLine() {
        return super.toFileLine() + SEPARATOR + teamSize;
    }

    /**
     * Повертає текстове представлення тімліда з UUID і всіма полями.
     *
     * @return рядок з даними тімліда
     */
    @Override
    public String toString() {
        return "TeamLead{" +
                "uuid=" + getUuid() +
                ", name='" + getName() + '\'' +
                ", position=" + getPosition().getTitle() +
                ", age=" + getAge() +
                ", salary=" + getSalary() +
                ", email='" + getEmail() + '\'' +
                ", bonus=" + getBonus() +
                ", teamSize=" + teamSize +
                '}';
    }

    /**
     * Порівнює тімлідів за всіма полями.
     *
     * @param o об'єкт для порівняння
     * @return true, якщо об'єкт є тімлідом з такими самими даними
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        TeamLead teamLead = (TeamLead) o;
        return teamSize == teamLead.teamSize;
    }

    /**
     * Обчислює хеш-код за всіма полями, узгоджено з {@link #equals(Object)}.
     *
     * @return хеш-код
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), teamSize);
    }

    /**
     * Перевіряє, що кількість людей у команді є додатним числом.
     *
     * @param teamSize кількість для перевірки
     * @return та сама кількість
     * @throws InvalidFieldValueException якщо кількість не додатна
     */
    private static int requireTeamSize(int teamSize) {
        if (teamSize <= 0) {
            throw new InvalidFieldValueException("Кількість людей у команді має бути додатним числом.");
        }
        return teamSize;
    }
}