package structures;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;

import hospital.Appointment;
import hospital.EmergencyWaitingRoom;
import patient.PatientRegistry;
import staff.StaffRoster;

public class AppData {
    public PatientRegistry registry;
    public StaffRoster roster;
    public HospitalGraph graph;
    public EmergencyWaitingRoom waitingRoom;
    public List<Appointment> appointments = new ArrayList<>();

    public AppData() {
        registry = new PatientRegistry();
        roster = new StaffRoster();
        graph = new HospitalGraph();
        waitingRoom = new EmergencyWaitingRoom();
    }

    // Expects a JSON file to contain data for an 'AppData'
    public static AppData loadFromFile(String filename) throws IOException {
        Gson gson = new Gson();

        try (FileReader r = new FileReader(filename)) {
            AppData data = gson.fromJson(r, AppData.class);

            if (data.waitingRoom != null)
                data.waitingRoom.restoreAfterLoad();

            if (data.roster != null)
                data.roster.restoreAfterLoad();

            return data;
        }
    }

    public static boolean writeToFile(AppData data, String filename)
            throws IOException {

        Gson gson = new Gson();

        if (data.waitingRoom != null)
            data.waitingRoom.prepareForSave();

        if (data.roster != null)
            data.roster.prepareForSave();

        try (FileWriter w = new FileWriter(filename)) {
            gson.toJson(data, w);
        }

        return true;
    }
}
