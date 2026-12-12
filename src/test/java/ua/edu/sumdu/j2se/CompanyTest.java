package ua.edu.sumdu.j2se;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести класу {@link Company}: створення, додавання працівників з урахуванням кількості,
 * захист колекції від змін ззовні, методи пошуку, зокрема за UUID, оновлення і видалення.
 */
class CompanyTest {

    /**
     * Створює список з працівниками всіх типів.
     *
     * @return список працівників
     */
    private List<Employee> employees() {
        List<Employee> employees = new ArrayList<>();
        employees.add(new FullTimeEmployee("Іван Петренко", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com",
                5000.0));
        employees.add(new ContractEmployee("Олена Коваль", Position.TESTER, 30, 25000.0, "olena@mail.com",
                12));
        employees.add(new FullTimeEmployee("Петро Сидоренко", Position.MANAGER, 40, 40000.0,
                "petro@mail.com", 10000.0));
        employees.add(new Intern("Анна Мельник", Position.DEVELOPER, 20, 15000.0, "anna@mail.com", 6,
                "СумДУ"));
        employees.add(new TeamLead("Максим Бондар", Position.DEVELOPER, 35, 60000.0, "maksym@mail.com",
                20000.0, 5));
        return employees;
    }

    /**
     * Створює компанію, до якої кожен працівник зі списку додано з кількістю 1.
     *
     * @param employees працівники для додавання
     * @return компанія з працівниками
     */
    private Company companyWith(List<Employee> employees) {
        Company company = new Company("IT Solutions");
        for (Employee employee : employees) {
            company.addNewEmployee(employee, 1);
        }
        return company;
    }

    /**
     * Нова компанія має назву без пробілів по краях і не має працівників.
     */
    @Test
    void shouldCreateCompanyWithoutEmployees() {
        Company company = new Company("  IT Solutions  ");

        assertEquals("IT Solutions", company.getName());
        assertTrue(company.getEmployees().isEmpty());
    }

    /**
     * Порожня назва в конструкторі або сетері спричиняє виняток.
     */
    @Test
    void shouldThrowExceptionWhenNameIsBlank() {
        Company company = new Company("IT Solutions");

        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new Company(" ");
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                company.setName(null);
            }
        });
        assertEquals("IT Solutions", company.getName());
    }

    /**
     * Новий працівник додається окремим записом із заданою кількістю.
     */
    @Test
    void shouldAddNewEmployeeWithQuantity() {
        Company company = new Company("IT Solutions");
        Employee employee = employees().get(0);

        company.addNewEmployee(employee, 3);

        assertEquals(1, company.getEmployees().size());
        assertEquals(3, company.getQuantity(employee));
    }

    /**
     * Повторне додавання такого самого працівника не створює нового запису,
     * а збільшує кількість, навіть якщо це інший об'єкт з тими самими даними.
     */
    @Test
    void shouldIncreaseQuantityWhenEmployeeAlreadyExists() {
        Company company = new Company("IT Solutions");
        Employee employee = new ContractEmployee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com",
                12);
        Employee sameData = new ContractEmployee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com",
                12);

        company.addNewEmployee(employee, 2);
        company.addNewEmployee(sameData, 3);

        assertEquals(1, company.getEmployees().size());
        assertEquals(5, company.getQuantity(employee));
    }

    /**
     * Працівники різних типів з однаковими базовими даними зберігаються окремими записами.
     */
    @Test
    void shouldKeepDifferentTypesAsSeparateRecords() {
        Company company = new Company("IT Solutions");
        Employee contract = new ContractEmployee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com",
                12);
        Employee fullTime = new FullTimeEmployee("Іван", Position.DEVELOPER, 25, 30000.0, "ivan@mail.com",
                5000.0);

        company.addNewEmployee(contract, 1);
        company.addNewEmployee(fullTime, 2);

        assertEquals(2, company.getEmployees().size());
        assertEquals(1, company.getQuantity(contract));
        assertEquals(2, company.getQuantity(fullTime));
    }

    /**
     * Працівник null або не додатна кількість спричиняють виняток, і компанія не змінюється.
     */
    @Test
    void shouldThrowExceptionWhenInvalidEmployeeOrQuantity() {
        Company company = new Company("IT Solutions");
        Employee employee = employees().get(0);

        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                company.addNewEmployee(null, 1);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                company.addNewEmployee(employee, 0);
            }
        });
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                company.addNewEmployee(employee, -2);
            }
        });
        assertTrue(company.getEmployees().isEmpty());
    }

    /**
     * Для працівника, якого немає в компанії, кількість дорівнює нулю.
     */
    @Test
    void shouldReturnZeroQuantityWhenEmployeeMissing() {
        List<Employee> employees = employees();
        Company company = new Company("IT Solutions");
        company.addNewEmployee(employees.get(0), 1);

        assertEquals(0, company.getQuantity(employees.get(1)));
    }

    /**
     * Зміна списку, отриманого через getEmployees, не змінює компанію.
     */
    @Test
    void shouldNotChangeCompanyWhenReturnedListChanged() {
        List<Employee> employees = employees();
        Company company = companyWith(employees);

        company.getEmployees().clear();
        company.getEmployees().add(new ContractEmployee("Інший", Position.ANALYST, 30, 1000.0,
                "other@mail.com", 12));

        assertEquals(employees, company.getEmployees());
    }

    /**
     * Пошук за ім'ям знаходить усіх, чиє ім'я містить текст, незалежно від регістру.
     */
    @Test
    void shouldFindByPartOfNameIgnoringCase() {
        List<Employee> employees = employees();
        Company company = companyWith(employees);

        List<Employee> expected = new ArrayList<>();
        expected.add(employees.get(0));
        expected.add(employees.get(2));
        assertEquals(expected, company.findByName("ПЕТР"));
    }

    /**
     * Пошук за посадою знаходить усіх працівників з цією посадою.
     */
    @Test
    void shouldFindByPosition() {
        List<Employee> employees = employees();
        Company company = companyWith(employees);

        List<Employee> expected = new ArrayList<>();
        expected.add(employees.get(0));
        expected.add(employees.get(3));
        expected.add(employees.get(4));
        assertEquals(expected, company.findByPosition(Position.DEVELOPER));
    }

    /**
     * Пошук за зарплатою включає працівників, зарплата яких дорівнює межам діапазону.
     */
    @Test
    void shouldFindBySalaryRangeIncludingBounds() {
        List<Employee> employees = employees();
        Company company = companyWith(employees);

        List<Employee> expected = new ArrayList<>();
        expected.add(employees.get(0));
        expected.add(employees.get(1));
        expected.add(employees.get(2));
        assertEquals(expected, company.findBySalaryRange(25000.0, 40000.0));
    }

    /**
     * Якщо жоден працівник не підходить, кожен метод пошуку повертає порожній список.
     */
    @Test
    void shouldReturnEmptyListWhenNothingFound() {
        Company company = companyWith(employees());

        assertTrue(company.findByName("Ярослав").isEmpty());
        assertTrue(company.findByPosition(Position.DESIGNER).isEmpty());
        assertTrue(company.findBySalaryRange(70000.0, 90000.0).isEmpty());
    }

    /**
     * Пошук за UUID повертає саме той об'єкт працівника, якому належить UUID.
     */
    @Test
    void shouldFindByUuid() {
        List<Employee> employees = employees();
        Company company = companyWith(employees);

        assertSame(employees.get(3), company.findByUuid(employees.get(3).getUuid()));
    }

    /**
     * Якщо працівника з таким UUID немає, пошук повертає null.
     */
    @Test
    void shouldReturnNullWhenUuidNotFound() {
        Company company = companyWith(employees());

        assertNull(company.findByUuid(UUID.randomUUID()));
    }

    /**
     * Оновлення замінює працівника на тому самому місці новим об'єктом,
     * а кількість працівника зберігається.
     */
    @Test
    void shouldUpdateEmployeeAndKeepQuantity() {
        List<Employee> employees = employees();
        Company company = companyWith(employees);
        Employee existing = employees.get(1);
        company.addNewEmployee(existing, 2);
        Employee updated = existing.clone();
        updated.setSalary(35000.0);

        company.update(existing, updated);

        assertSame(updated, company.getEmployees().get(1));
        assertEquals(5, company.getEmployees().size());
        assertEquals(3, company.getQuantity(updated));
        assertEquals(0, company.getQuantity(existing));
    }

    /**
     * Якщо працівника немає в компанії або компанія порожня, оновлення кидає
     * {@link EmployeeNotFoundException} і нічого не змінює.
     */
    @Test
    void shouldThrowEmployeeNotFoundExceptionWhenUpdatingMissingEmployee() {
        List<Employee> employees = employees();
        Company company = companyWith(employees.subList(0, 3));
        Company emptyCompany = new Company("IT Solutions");
        Employee missing = employees.get(4);
        Employee updated = missing.clone();
        updated.setAge(36);

        assertThrows(EmployeeNotFoundException.class, new Executable() {
            @Override
            public void execute() {
                company.update(missing, updated);
            }
        });
        assertThrows(EmployeeNotFoundException.class, new Executable() {
            @Override
            public void execute() {
                emptyCompany.update(missing, updated);
            }
        });

        assertEquals(employees.subList(0, 3), company.getEmployees());
        assertTrue(emptyCompany.getEmployees().isEmpty());
    }

    /**
     * Новий працівник null спричиняє {@link IllegalArgumentException}, а працівник,
     * який уже є в компанії окремим записом, — {@link DuplicateEmployeeException}.
     * Компанія при цьому не змінюється.
     */
    @Test
    void shouldThrowExceptionWhenNewEmployeeIsNullOrDuplicate() {
        List<Employee> employees = employees();
        Company company = companyWith(employees);

        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                company.update(employees.get(0), null);
            }
        });
        assertThrows(DuplicateEmployeeException.class, new Executable() {
            @Override
            public void execute() {
                company.update(employees.get(0), employees.get(2).clone());
            }
        });

        assertEquals(employees, company.getEmployees());
    }

    /**
     * Видалення прибирає працівника разом з його кількістю,
     * а кількості інших працівників не зсуваються.
     */
    @Test
    void shouldDeleteEmployeeWithQuantity() {
        List<Employee> employees = employees();
        Company company = companyWith(employees);
        company.addNewEmployee(employees.get(1), 1);
        company.addNewEmployee(employees.get(2), 4);

        company.delete(employees.get(1));

        assertEquals(4, company.getEmployees().size());
        assertFalse(company.getEmployees().contains(employees.get(1)));
        assertEquals(0, company.getQuantity(employees.get(1)));
        assertEquals(5, company.getQuantity(employees.get(2)));
    }

    /**
     * Якщо працівника немає в компанії або компанія порожня, видалення кидає
     * {@link EmployeeNotFoundException} і нічого не змінює.
     */
    @Test
    void shouldThrowEmployeeNotFoundExceptionWhenDeletingMissingEmployee() {
        List<Employee> employees = employees();
        Company company = companyWith(employees.subList(0, 3));
        Company emptyCompany = new Company("IT Solutions");

        assertThrows(EmployeeNotFoundException.class, new Executable() {
            @Override
            public void execute() {
                company.delete(employees.get(4));
            }
        });
        assertThrows(EmployeeNotFoundException.class, new Executable() {
            @Override
            public void execute() {
                emptyCompany.delete(employees.get(4));
            }
        });

        assertEquals(employees.subList(0, 3), company.getEmployees());
        assertTrue(emptyCompany.getEmployees().isEmpty());
    }

    /**
     * Після пошуку компанія містить тих самих працівників у тому самому порядку
     * і з тими самими кількостями.
     */
    @Test
    void shouldNotChangeCompanyDuringSearch() {
        List<Employee> employees = employees();
        Company company = companyWith(employees);
        company.addNewEmployee(employees.get(0), 2);

        company.findByName("петр");
        company.findByPosition(Position.DEVELOPER);
        company.findBySalaryRange(25000.0, 40000.0);

        assertEquals(employees, company.getEmployees());
        assertEquals(3, company.getQuantity(employees.get(0)));
    }
}