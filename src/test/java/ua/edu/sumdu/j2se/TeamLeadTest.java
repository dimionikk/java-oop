package ua.edu.sumdu.j2se;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести класу {@link TeamLead}: створення об'єкта,
 * перевірка вхідних даних, виведення і порівняння.
 */
class TeamLeadTest {

    /**
     * Створює тімліда з коректними даними.
     *
     * @return коректний тімлід
     */
    private TeamLead validTeamLead() {
        return new TeamLead("Олег", Position.DEVELOPER, 35, 60000.0, "oleg@mail.com", 15000.0, 5);
    }

    /**
     * Коректні дані створюють об'єкт з тими самими значеннями.
     */
    @Test
    void shouldCreateTeamLeadWithValidData() {
        TeamLead teamLead = validTeamLead();

        assertEquals("Олег", teamLead.getName());
        assertEquals(15000.0, teamLead.getBonus());
        assertEquals(5, teamLead.getTeamSize());
    }

    /**
     * Недодатна кількість людей у команді спричиняє виняток.
     */
    @Test
    void shouldThrowExceptionWhenTeamSizeNotPositive() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new TeamLead("Олег", Position.DEVELOPER, 35, 60000.0, "oleg@mail.com", 15000.0, 0);
            }
        });
    }

    /**
     * Некоректні дані батьківського класу перевіряються і в похідному класі.
     */
    @Test
    void shouldThrowExceptionWhenInvalidParentData() {
        assertThrows(IllegalArgumentException.class, new Executable() {
            @Override
            public void execute() {
                new TeamLead("Олег", Position.DEVELOPER, 35, 60000.0, "oleg@mail.com", -1.0, 5);
            }
        });
    }

    /**
     * Через посилання базового типу викликається toString() похідного класу.
     */
    @Test
    void shouldUseOwnToStringThroughBaseReference() {
        Employee employee = validTeamLead();

        assertEquals("TeamLead{uuid=" + employee.getUuid()
                + ", name='Олег', position=Розробник, age=35, salary=60000.0, "
                + "email='oleg@mail.com', bonus=15000.0, teamSize=5}", employee.toString());
    }

    /**
     * Тімліди з різною кількістю людей у команді не рівні.
     */
    @Test
    void shouldNotBeEqualWhenTeamSizeDiffers() {
        TeamLead first = validTeamLead();
        TeamLead second = validTeamLead();

        second.setTeamSize(8);

        assertNotEquals(first, second);
    }
}