package ua.edu.sumdu.j2se;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести класу {@link Employee}: перевірка вхідних даних, UUID, виведення, копіювання,
 * порівняння за ім'ям і сортування списку працівників.
 */
class EmployeeTest {

    /**
     * Створює працівника з коректними даними.
     * Клас {@link Employee} абстрактний, тому об'єкт створюється через анонімний підклас
     * з порожнім тілом {@code {}}, який нічого не додає до {@link Employee}.
     *
     * @return коректний працівник
     */
    private Employee validEmployee() {
        return new Employee("Дмитро", Position.DEVELOPER, 19, 30000.0, "test952@gmail.com") {
        };
    }

    /**
     * Коректні дані створюють об'єкт з тими самими значеннями.
     */
    @Test
    void shouldCreateEmployeeWithValidData() {
        Employee employee = validEmployee();

        assertEquals("Дмитро", employee.getName());
        assertEquals(19, employee.getAge());
        assertEquals("test952@gmail.com", employee.getEmail());
    }

    /**
     * Некоректний вік у сетері спричиняє виняток.
     */
    @Test
    void shouldThrowExceptionWhenInvalidAgeInSetter() {
        Employee employee = validEmployee();

        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                employee.setAge(-1);
            }
        });
    }

    /**
     * Після невдалого виклику сетера поле зберігає старе значення.
     */
    @Test
    void shouldKeepOldValueWhenSetterFails() {
        Employee employee = validEmployee();

        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                employee.setSalary(-100);
            }
        });
        assertEquals(30000.0, employee.getSalary());
    }

    /**
     * Некоректні параметри конструктора спричиняють виняток.
     */
    @Test
    void shouldThrowExceptionWhenInvalidConstructorData() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new Employee("", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com") {
                };
            }
        });
    }

    /**
     * Посада null у конструкторі спричиняє виняток.
     */
    @Test
    void shouldThrowExceptionWhenPositionIsNull() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new Employee("Іван", null, 25, 30000.0, "ivan@mail.com") {
                };
            }
        });
    }

    /**
     * Email без символу @ спричиняє виняток з повідомленням про email.
     */
    @Test
    void shouldThrowExceptionWhenInvalidEmail() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new Employee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan.mail.com") {
                };
            }
        });

        assertTrue(e.getMessage().contains("Email"));
    }

    /**
     * toString() повертає UUID і всі поля працівника.
     */
    @Test
    void shouldReturnAllFieldsInToString() {
        Employee employee = validEmployee();

        assertEquals("Employee{uuid=" + employee.getUuid()
                + ", name='Дмитро', position=Розробник, age=19, salary=30000.0, "
                + "email='test952@gmail.com'}", employee.toString());
    }

    /**
     * Кожен новий працівник автоматично отримує власний UUID.
     * Працівники з однаковими даними мають різні UUID, але залишаються рівними,
     * бо UUID не враховується в equals().
     */
    @Test
    void shouldGenerateUniqueUuidForEachEmployee() {
        Employee first = validEmployee();
        Employee second = validEmployee();

        assertNotNull(first.getUuid());
        assertNotEquals(first.getUuid(), second.getUuid());
        assertEquals(first, second);
    }

    /**
     * UUID працівника не змінюється після зміни його даних.
     */
    @Test
    void shouldKeepSameUuidAfterChangingData() {
        Employee employee = validEmployee();
        UUID uuid = employee.getUuid();

        employee.setName("Олег");
        employee.setSalary(45000.0);

        assertEquals(uuid, employee.getUuid());
    }

    /**
     * Копія працівника має той самий клас, ті самі дані і той самий UUID,
     * але є окремим об'єктом.
     */
    @Test
    void shouldCloneEmployeeWithSameDataAndUuid() {
        Employee anna = new Intern("Анна", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6, "СумДУ");

        Employee copy = anna.clone();

        assertNotSame(anna, copy);
        assertEquals(Intern.class, copy.getClass());
        assertEquals(anna, copy);
        assertEquals(anna.getUuid(), copy.getUuid());
    }

    /**
     * Зміна копії не змінює оригінал.
     */
    @Test
    void shouldNotChangeOriginalWhenCloneChanged() {
        TeamLead maksym = new TeamLead("Максим", Position.DEVELOPER, 35, 60000.0, "maksym@mail.com", 20000.0, 5);

        TeamLead copy = (TeamLead) maksym.clone();
        copy.setSalary(70000.0);
        copy.setTeamSize(8);

        assertEquals(60000.0, maksym.getSalary());
        assertEquals(5, maksym.getTeamSize());
    }

    /**
     * Працівники порівнюються за ім'ям в порядку українського алфавіту,
     * а однакові імена дають нуль незалежно від типу працівника.
     */
    @Test
    void shouldCompareEmployeesByName() {
        Employee anna = new Intern("Анна", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6, "СумДУ");
        Employee ivan = new ContractEmployee("Іван", Position.TESTER, 30, 25000.0, "ivan@mail.com", 12);
        Employee otherIvan = new FullTimeEmployee("Іван", Position.MANAGER, 40, 40000.0, "ivan2@mail.com",
                5000.0);

        assertTrue(anna.compareTo(ivan) < 0);
        assertTrue(ivan.compareTo(anna) > 0);
        assertEquals(0, ivan.compareTo(otherIvan));
    }

    /**
     * Сортування порожнього списку не спричиняє помилки, і список лишається порожнім.
     */
    @Test
    void shouldSortEmptyList() {
        List<Employee> employees = new ArrayList<>();

        Collections.sort(employees);

        assertTrue(employees.isEmpty());
    }

    /**
     * Список з одного працівника після сортування не змінюється.
     */
    @Test
    void shouldSortListWithOneEmployee() {
        Employee ivan = new ContractEmployee("Іван", Position.TESTER, 30, 25000.0, "ivan@mail.com", 12);
        List<Employee> employees = new ArrayList<>();
        employees.add(ivan);

        Collections.sort(employees);

        assertEquals(List.of(ivan), employees);
    }

    /**
     * Працівники різних типів сортуються за ім'ям в порядку українського алфавіту:
     * літера І стоїть після А і перед М.
     */
    @Test
    void shouldSortEmployeesByName() {
        Employee ivan = new FullTimeEmployee("Іван Петренко", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com",
                5000.0);
        Employee olena = new ContractEmployee("Олена Коваль", Position.TESTER, 30, 25000.0, "olena@mail.com",
                12);
        Employee petro = new FullTimeEmployee("Петро Сидоренко", Position.MANAGER, 40, 40000.0,
                "petro@mail.com", 10000.0);
        Employee anna = new Intern("Анна Мельник", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6,
                "СумДУ");
        Employee maksym = new TeamLead("Максим Бондар", Position.DEVELOPER, 35, 60000.0,
                "maksym@mail.com", 20000.0, 5);
        List<Employee> employees = new ArrayList<>(List.of(ivan, olena, petro, anna, maksym));

        Collections.sort(employees);

        assertEquals(List.of(anna, ivan, maksym, olena, petro), employees);
    }

    /**
     * Працівники з однаковим ім'ям після сортування лишаються в тому порядку,
     * в якому були у списку, бо сортування стабільне.
     */
    @Test
    void shouldKeepOrderOfEmployeesWithSameName() {
        Employee firstIvan = new ContractEmployee("Іван", Position.TESTER, 30, 25000.0, "ivan@mail.com", 12);
        Employee anna = new Intern("Анна", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6, "СумДУ");
        Employee secondIvan = new FullTimeEmployee("Іван", Position.MANAGER, 40, 40000.0, "ivan2@mail.com",
                5000.0);
        List<Employee> employees = new ArrayList<>(List.of(firstIvan, anna, secondIvan));

        Collections.sort(employees);

        assertEquals(List.of(anna, firstIvan, secondIvan), employees);
    }
}