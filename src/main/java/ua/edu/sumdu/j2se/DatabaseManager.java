package ua.edu.sumdu.j2se;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Properties;

/**
 * Зберігає працівників у таблицю employees бази даних.
 * Параметри підключення зчитуються з файлу конфігурації.
 */
public class DatabaseManager {
    private static final String INSERT_SQL = """
            INSERT INTO employees (type, name, position, age, salary, email,
                                   contract_months, bonus, university, team_size)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final String url;
    private final String user;
    private final String password;

    /**
     * Створює менеджер БД, зчитуючи параметри підключення з файлу конфігурації.
     *
     * @param configPath шлях до файлу з параметрами db.url, db.user, db.password
     * @throws IOException              якщо файл не вдалося прочитати
     * @throws IllegalArgumentException якщо у файлі немає одного з параметрів
     */
    public DatabaseManager(String configPath) throws IOException {
        Properties properties = new Properties();
        try (Reader reader = new FileReader(configPath, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        url = requireProperty(properties, "db.url");
        user = requireProperty(properties, "db.user");
        password = requireProperty(properties, "db.password");
    }

    /**
     * Додає працівника в таблицю employees. У поле type записується назва
     * класу об'єкта, поля, яких у цього класу немає, записуються як NULL.
     *
     * @param employee працівник для збереження
     * @throws SQLException якщо не вдалося підключитися до БД або виконати запит
     */
    public void saveEmployee(Employee employee) throws SQLException {
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            statement.setString(1, employee.getClass().getSimpleName());
            statement.setString(2, employee.getName());
            statement.setString(3, employee.getPosition().name());
            statement.setInt(4, employee.getAge());
            statement.setDouble(5, employee.getSalary());
            statement.setString(6, employee.getEmail());
            setSubclassFields(statement, employee);
            statement.executeUpdate();
        }
    }

    /**
     * Заповнює параметри запиту для полів похідних класів.
     * Якщо працівник не має такого поля, параметр отримує NULL.
     *
     * @param statement запит, параметри якого заповнюються
     * @param employee  працівник, з якого беруться значення
     * @throws SQLException якщо не вдалося встановити параметр
     */
    private static void setSubclassFields(PreparedStatement statement, Employee employee)
            throws SQLException {
        if (employee instanceof ContractEmployee contractEmployee) {
            statement.setInt(7, contractEmployee.getContractMonths());
        } else {
            statement.setNull(7, Types.INTEGER);
        }
        if (employee instanceof FullTimeEmployee fullTimeEmployee) {
            statement.setDouble(8, fullTimeEmployee.getBonus());
        } else {
            statement.setNull(8, Types.DOUBLE);
        }
        if (employee instanceof Intern intern) {
            statement.setString(9, intern.getUniversity());
        } else {
            statement.setNull(9, Types.VARCHAR);
        }
        if (employee instanceof TeamLead teamLead) {
            statement.setInt(10, teamLead.getTeamSize());
        } else {
            statement.setNull(10, Types.INTEGER);
        }
    }

    /**
     * Повертає значення параметра з файлу конфігурації.
     *
     * @param properties зчитані параметри
     * @param key        назва параметра
     * @return значення без пробілів по краях
     * @throws IllegalArgumentException якщо параметра немає або він порожній
     */
    private static String requireProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("У файлі конфігурації немає параметра " + key + ".");
        }
        return value.trim();
    }
}