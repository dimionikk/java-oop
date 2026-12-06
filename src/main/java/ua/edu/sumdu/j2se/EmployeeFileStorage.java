package ua.edu.sumdu.j2se;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Збереження працівників у текстовий файл.
 * Кожен працівник займає один рядок у форматі {@link Employee#toFileLine()}.
 */
public class EmployeeFileStorage {

    /**
     * Записує всіх працівників у файл, по одному на рядок.
     * Попередній вміст файлу замінюється. Якщо записати файл не вдалося,
     * виводить повідомлення про помилку.
     *
     * @param employees список працівників для збереження
     * @param fileName  шлях до файлу
     */
    public static void save(List<Employee> employees, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, StandardCharsets.UTF_8))) {
            for (Employee employee : employees) {
                writer.write(employee.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Помилка запису у файл " + fileName + ": " + e.getMessage());
            return;
        }
        System.out.println("Збережено працівників у файл " + fileName + ": " + employees.size() + ".");
    }
}