package ua.edu.sumdu.j2se.gui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ua.edu.sumdu.j2se.Company;
import ua.edu.sumdu.j2se.ContractEmployee;
import ua.edu.sumdu.j2se.Employee;
import ua.edu.sumdu.j2se.EmployeeFileStorage;
import ua.edu.sumdu.j2se.FullTimeEmployee;
import ua.edu.sumdu.j2se.Intern;
import ua.edu.sumdu.j2se.Position;
import ua.edu.sumdu.j2se.TeamLead;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Графічний інтерфейс програми на JavaFX: форма для додавання працівників до компанії,
 * короткий список усіх працівників з їхніми UUID і пошук працівника за UUID.
 * Компанія зчитується з файлу під час запуску.
 */
public class MainApp extends Application {
    private static final String FILE_NAME = "input.txt";
    private static final String CONTRACT = "Працівник за контрактом";
    private static final String FULL_TIME = "Штатний працівник";
    private static final String INTERN = "Стажист";
    private static final String TEAM_LEAD = "Тімлід";

    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField nameField = new TextField();
    private final ComboBox<String> positionBox = new ComboBox<>();
    private final TextField ageField = new TextField();
    private final TextField salaryField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField bonusField = new TextField();
    private final TextField contractMonthsField = new TextField();
    private final TextField universityField = new TextField();
    private final TextField teamSizeField = new TextField();
    private final TextField quantityField = new TextField();
    private final Label statusLabel = new Label();
    private final TextArea listArea = new TextArea();
    private final TextField uuidField = new TextField();
    private final TextArea resultArea = new TextArea();

    private Company company;

    /**
     * Точка входу. Запускає JavaFX-застосунок.
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Зчитує компанію з файлу і показує головне вікно.
     * Якщо компанію зчитати не вдалося, показує повідомлення про помилку і завершує роботу.
     *
     * @param stage головне вікно застосунку
     */
    @Override
    public void start(Stage stage) {
        try {
            company = EmployeeFileStorage.loadCompany(FILE_NAME);
        } catch (IOException | IllegalArgumentException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Помилка");
            alert.setHeaderText("Не вдалося зчитати компанію з файлу " + FILE_NAME);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            Platform.exit();
            return;
        }

        VBox collectionBox = createCollectionBox();
        HBox root = new HBox(15, createFormBox(), collectionBox);
        HBox.setHgrow(collectionBox, Priority.ALWAYS);
        root.setPadding(new Insets(15));

        stage.setTitle("Облік працівників");
        stage.setScene(new Scene(root, 1100, 600));
        stage.show();
    }

    /**
     * Створює форму для додавання працівника: тип, поля для введення даних,
     * кнопку «Додати» і напис з результатом додавання.
     *
     * @return блок з формою
     */
    private VBox createFormBox() {
        typeBox.getItems().addAll(CONTRACT, FULL_TIME, INTERN, TEAM_LEAD);
        typeBox.setValue(CONTRACT);
        typeBox.setOnAction(e -> updateTypeFields());
        for (Position position : Position.values()) {
            positionBox.getItems().add(position.getTitle());
        }
        positionBox.getSelectionModel().selectFirst();
        updateTypeFields();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0, new Label("Тип:"), typeBox);
        grid.addRow(1, new Label("Ім'я:"), nameField);
        grid.addRow(2, new Label("Посада:"), positionBox);
        grid.addRow(3, new Label("Вік:"), ageField);
        grid.addRow(4, new Label("Зарплата:"), salaryField);
        grid.addRow(5, new Label("Email:"), emailField);
        grid.addRow(6, new Label("Річна премія:"), bonusField);
        grid.addRow(7, new Label("Термін контракту (місяців):"), contractMonthsField);
        grid.addRow(8, new Label("Навчальний заклад:"), universityField);
        grid.addRow(9, new Label("Кількість людей у команді:"), teamSizeField);
        grid.addRow(10, new Label("Кількість:"), quantityField);

        Button addButton = new Button("Додати");
        addButton.setOnAction(e -> addEmployee());
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(380);

        return new VBox(10, new Label("Новий працівник"), grid, addButton, statusLabel);
    }

    /**
     * Створює блок з коротким списком працівників і пошуком за UUID:
     * поле для UUID, кнопку «Знайти» і поле з повною інформацією про знайденого працівника.
     *
     * @return блок зі списком і пошуком
     */
    private VBox createCollectionBox() {
        listArea.setEditable(false);
        showEmployees();

        uuidField.setPromptText("UUID працівника");
        Button findButton = new Button("Знайти");
        findButton.setOnAction(e -> findByUuid());
        HBox searchBox = new HBox(10, uuidField, findButton);
        HBox.setHgrow(uuidField, Priority.ALWAYS);

        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setPrefRowCount(4);

        VBox box = new VBox(10, new Label("Працівники компанії \"" + company.getName() + "\""), listArea,
                new Label("Пошук за UUID"), searchBox, resultArea);
        VBox.setVgrow(listArea, Priority.ALWAYS);
        return box;
    }

    /**
     * Вмикає лише ті поля форми, які потрібні для обраного типу працівника.
     */
    private void updateTypeFields() {
        String type = typeBox.getValue();
        bonusField.setDisable(!type.equals(FULL_TIME) && !type.equals(TEAM_LEAD));
        contractMonthsField.setDisable(!type.equals(CONTRACT) && !type.equals(INTERN));
        universityField.setDisable(!type.equals(INTERN));
        teamSizeField.setDisable(!type.equals(TEAM_LEAD));
    }

    /**
     * Створює працівника з даних форми і додає його до компанії через
     * {@link Company#addNewEmployee(Employee, int)}. UUID працівник отримує автоматично
     * під час створення. Після додавання оновлює список працівників.
     * Якщо дані некоректні, показує повідомлення про помилку і нічого не додає.
     */
    private void addEmployee() {
        try {
            Employee employee = createEmployee();
            int quantity = parseInt(quantityField, "Кількість");
            company.addNewEmployee(employee, quantity);
            statusLabel.setText("Працівника додано. Кількість: " + company.getQuantity(employee) + ".");
            showEmployees();
        } catch (IllegalArgumentException e) {
            statusLabel.setText("Помилка: " + e.getMessage());
        }
    }

    /**
     * Створює працівника обраного у формі типу з введених даних.
     *
     * @return новий працівник
     * @throws IllegalArgumentException якщо хоча б одне поле некоректне
     */
    private Employee createEmployee() {
        String name = nameField.getText();
        Position position = Position.values()[positionBox.getSelectionModel().getSelectedIndex()];
        int age = parseInt(ageField, "Вік");
        double salary = parseDouble(salaryField, "Зарплата");
        String email = emailField.getText();

        switch (typeBox.getValue()) {
            case CONTRACT -> {
                return new ContractEmployee(name, position, age, salary, email,
                        parseInt(contractMonthsField, "Термін контракту"));
            }
            case FULL_TIME -> {
                return new FullTimeEmployee(name, position, age, salary, email,
                        parseDouble(bonusField, "Річна премія"));
            }
            case INTERN -> {
                return new Intern(name, position, age, salary, email,
                        parseInt(contractMonthsField, "Термін контракту"), universityField.getText());
            }
            default -> {
                return new TeamLead(name, position, age, salary, email,
                        parseDouble(bonusField, "Річна премія"),
                        parseInt(teamSizeField, "Кількість людей у команді"));
            }
        }
    }

    /**
     * Показує короткий список працівників компанії: тип, ім'я і UUID кожного.
     * Якщо працівників немає, показує повідомлення, що список порожній.
     */
    private void showEmployees() {
        List<Employee> employees = company.getEmployees();
        if (employees.isEmpty()) {
            listArea.setText("Список порожній.");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (Employee employee : employees) {
            text.append(employee.getClass().getSimpleName()).append(": ").append(employee.getName())
                    .append(" | UUID: ").append(employee.getUuid()).append('\n');
        }
        listArea.setText(text.toString());
    }

    /**
     * Шукає працівника за UUID з поля пошуку і показує повну інформацію про нього
     * або повідомлення, що працівника не знайдено.
     * Якщо рядок не є коректним UUID, показує повідомлення про помилку.
     */
    private void findByUuid() {
        UUID uuid;
        try {
            uuid = UUID.fromString(uuidField.getText().trim());
        } catch (IllegalArgumentException e) {
            resultArea.setText("Помилка: некоректний формат UUID.");
            return;
        }
        Employee employee = company.findByUuid(uuid);
        if (employee == null) {
            resultArea.setText("Працівника з таким UUID не знайдено.");
            return;
        }
        resultArea.setText(employee + "\nКількість: " + company.getQuantity(employee));
    }

    /**
     * Перетворює текст поля на ціле число.
     *
     * @param field     поле з текстом
     * @param fieldName назва поля для повідомлення про помилку
     * @return ціле число з поля
     * @throws IllegalArgumentException якщо текст не є цілим числом
     */
    private static int parseInt(TextField field, String fieldName) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле \"" + fieldName + "\" має бути цілим числом.");
        }
    }

    /**
     * Перетворює текст поля на дійсне число. Кома замінюється на крапку.
     *
     * @param field     поле з текстом
     * @param fieldName назва поля для повідомлення про помилку
     * @return число з поля
     * @throws IllegalArgumentException якщо текст не є числом
     */
    private static double parseDouble(TextField field, String fieldName) {
        try {
            return Double.parseDouble(field.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле \"" + fieldName + "\" має бути числом.");
        }
    }
}