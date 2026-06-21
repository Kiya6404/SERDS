package com.serds.util;

import com.serds.model.Incident;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class IncidentLogger {

    private static final String LOG_FILE    = "incident_log.txt";
    private static final String SERIAL_FILE = "incidents.ser";
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void logToFile(Incident inc) {
        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(String.format("[%s] %s | %s | %s | %s | %s%n",
                    LocalDateTime.now().format(FMT),
                    inc.getIncidentId(), inc.getAlertType(),
                    inc.getIncidentType(), inc.getPriorityLevel(),
                    inc.getAddress() + ", " + inc.getSubCity()));
        } catch (IOException e) {
            System.err.println("Log write failed: " + e.getMessage());
        }
    }

    public static List<String> readLog() {
        List<String> lines = new ArrayList<>();
        File file = new File(LOG_FILE);
        if (!file.exists()) return lines;
        try (FileReader fr = new FileReader(file);
             BufferedReader br = new BufferedReader(fr)) {
            String line;
            while ((line = br.readLine()) != null) lines.add(line);
        } catch (IOException e) {
            System.err.println("Log read failed: " + e.getMessage());
        }
        return lines;
    }

    public static void exportToCSV(String outputPath) throws IOException {
        List<String> lines = readLog();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
            writer.write("log_entry");
            writer.newLine();

            for (String line : lines) {
                writer.write(csv(line));
                writer.newLine();
            }
        }
    }

    private static String csv(String value) {
        String safeValue = value == null ? "" : value;
        return '"' + safeValue.replace("\"", "\"\"") + '"';
    }

    @SuppressWarnings("unchecked")
    public static void serialize(Incident inc) {
        List<Incident> list = deserializeAll();
        list.add(inc);
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(SERIAL_FILE))) {
            oos.writeObject(list);
        } catch (IOException e) {
            System.err.println("Serialize failed: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Incident> deserializeAll() {
        File f = new File(SERIAL_FILE);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<Incident>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
