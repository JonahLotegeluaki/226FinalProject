package controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.JTable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gui.DashboardPanel;
import gui.MainWindow;
import hospital.Appointment;
import staff.Seniority;
import staff.StaffMember;
import structures.AppData;

class DashboardControllerTest {

    private AppData ad;
    private DashboardPanel panel;
    private DashboardController controller;
    private MainWindow window;
    private StaffMember doctor;

    private final DateTimeFormatter inputFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

   @BeforeEach
void setUp() {
    ad = new AppData();

    doctor = new StaffMember(
            "D001", "Dr. Test", Seniority.ATTENDING);

    ad.roster.addStaff(doctor);

    // Create the dashboard panel without opening a JFrame
    panel = new DashboardPanel();

    // These tests only update the dashboard, so no window is needed
    controller = new DashboardController(null, panel, ad);
}

    @Test
    void displayUpcomingAppointments() {

        LocalDateTime appointmentTime =
                LocalDateTime.now().plusDays(2)
                        .withSecond(0).withNano(0);

        String dateTime = appointmentTime.format(inputFormatter);

        ad.appointments.add(new Appointment(
                "P001",
                "D001",
                dateTime,
                true
        ));

        controller.updateDashboard();

        JTable table = panel.getAppointmentTable();

        assertEquals(1, table.getRowCount());

        assertEquals("P001", table.getValueAt(0, 0));
        assertEquals("Dr. Test", table.getValueAt(0, 1));
        assertEquals(
                appointmentTime.format(
                        DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a")),
                table.getValueAt(0, 2)
        );
        assertEquals("Confirmed", table.getValueAt(0, 3));
    }

    @Test
    void excludePastAppointments() {

        String pastDate = LocalDateTime.now()
                .minusDays(1)
                .format(inputFormatter);

        String invalidDate = "not-a-valid-date";

        ad.appointments.add(new Appointment(
                "P001", "D001", pastDate, true));

        ad.appointments.add(new Appointment(
                "P002", "D001", invalidDate, false));

        controller.updateDashboard();

        JTable table = panel.getAppointmentTable();

        assertEquals(0, table.getRowCount());
    }

    @Test
    void sortUpcomingAppointments() {

        LocalDateTime tomorrow =
                LocalDateTime.now().plusDays(1)
                        .withSecond(0).withNano(0);

        LocalDateTime threeDays =
                LocalDateTime.now().plusDays(3)
                        .withSecond(0).withNano(0);

        LocalDateTime twoDays =
                LocalDateTime.now().plusDays(2)
                        .withSecond(0).withNano(0);

        // Intentionally add appointments out of order
        ad.appointments.add(new Appointment(
                "P003", "D001",
                threeDays.format(inputFormatter), true));

        ad.appointments.add(new Appointment(
                "P001", "D001",
                tomorrow.format(inputFormatter), false));

        ad.appointments.add(new Appointment(
                "P002", "D001",
                twoDays.format(inputFormatter), true));

        controller.updateDashboard();

        JTable table = panel.getAppointmentTable();

        assertEquals(3, table.getRowCount());

        assertEquals("P001", table.getValueAt(0, 0));
        assertEquals("P002", table.getValueAt(1, 0));
        assertEquals("P003", table.getValueAt(2, 0));
    }
}
