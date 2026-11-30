import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Main {
    private static Alarm activeAlarm;
    private static LocalDateTime confirmationDeadline;

    public static void main(String[] args) {
        Clip alarmSound = loadAlarmSound();

        ArrayList<Alarm> alarms = new ArrayList<>();

        File saveFile = new File("data/alarms.txt");
        loadAlarms(alarms, saveFile);
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        Thread alarmChecker = createAlarmChecker(alarms, saveFile, alarmSound);
        alarmChecker.start();
        try {
            runMenu(br, alarms, saveFile, alarmSound);
        } catch (IOException e) {
            System.out.println("Could not read your choice.");
        } finally {
            alarmChecker.interrupt();

            synchronized (alarms) {
                if (alarmSound != null) {
                    alarmSound.close();
                }
            }
        }
    }

    private static void loadAlarms(ArrayList<Alarm> alarms, File saveFile) {
        if (saveFile.exists()) {
            try {
                BufferedReader fileReader = new BufferedReader(
                        new FileReader(saveFile));
                String savedLine = fileReader.readLine();

                while (savedLine != null) {
                    String[] parts = savedLine.split("\\|", -1);

                    if (parts.length == 4) {
                        try {
                            LocalDateTime scheduledTime = LocalDateTime.parse(parts[0]);
                            Alarm savedAlarm = new Alarm(scheduledTime, parts[1], parts[2]);

                            if (parts[3].equals("true")) {
                                savedAlarm.confirm();
                            } else if (parts[3].equals("missed")) {
                                savedAlarm.markMissed();
                            }

                            alarms.add(savedAlarm);
                        } catch (DateTimeParseException e) {
                            System.out.println("Skipped a saved alarm with an invalid date or time.");
                        }
                    }
                    savedLine = fileReader.readLine();
                }

                fileReader.close();
            } catch (IOException e) {
                System.out.println("Could not read saved alarms");
            }
        }
    }

    private static Thread createAlarmChecker(ArrayList<Alarm> alarms, File saveFile, Clip alarmSound) {
        return new Thread(new Runnable() {

            @Override
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        return;
                    }
                    // The menu can add alarms while the checker scans the same list, so both use this lock
                    synchronized (alarms) {
                        LocalDateTime currentTime = LocalDateTime.now();
                        if (activeAlarm != null && !currentTime.isBefore(confirmationDeadline)) {
                            if (alarmSound != null && alarmSound.isOpen()) {
                                alarmSound.stop();
                            }
                            System.out.println("Time expired: " + activeAlarm.getLabel());
                            activeAlarm.markMissed();
                            saveAlarms(alarms, saveFile);
                            System.out.println("Simulated SMS to " + activeAlarm.getPartnerPhoneNumber()
                                    + ": The user did not confirm they were awake for "
                                    + activeAlarm.getLabel() + ".");
                            activeAlarm = null;
                        }

                        for (Alarm alarm : alarms) {
                            if (activeAlarm == null && alarm.isDue(currentTime)) {
                                activeAlarm = alarm;
                                confirmationDeadline = currentTime.plusSeconds(15);
                                alarm.markTriggered();
                                System.out.println("\nAlarm triggered: " +
                                        alarm.getLabel());
                                System.out.println("Type awake and press Enter within 15 seconds.");
                                if (alarmSound != null && alarmSound.isOpen()) {
                                    alarmSound.setFramePosition(0);
                                    alarmSound.loop(Clip.LOOP_CONTINUOUSLY);
                                }
                            }

                        }
                    }
                }
            }
        });
    }

    private static void runMenu(BufferedReader br, ArrayList<Alarm> alarms, File saveFile, Clip alarmSound) throws IOException {
        while (true) {
            System.out.println("Accountability Alarm App");
            System.out.println("1. Create an alarm");
            System.out.println("2. List alarms");
            System.out.println("3. Exit");
            System.out.println("4. View wake-up history");
            System.out.print("Choose an option: ");

            String choice = br.readLine();
            if (choice == null) {
                break;
            }
            if ("awake".equalsIgnoreCase(choice.trim())) {
                synchronized (alarms) {
                    if (activeAlarm == null) {
                        System.out.println("No alarm is waiting for confirmation.");
                    } else if (!LocalDateTime.now().isBefore(confirmationDeadline)) {
                        System.out.println("The response window has ended.");
                    } else {
                        if (alarmSound != null && alarmSound.isOpen()) {
                            alarmSound.stop();
                        }
                        activeAlarm.confirm();
                        saveAlarms(alarms, saveFile);
                        System.out.println("Confirmed: " + activeAlarm.getLabel());
                        activeAlarm = null;
                    }
                }
            } else if (choice.equals("1")) {
                if (!createAlarm(br, alarms, saveFile)) {
                    break;
                }
            } else if (choice.equals("2")) {
                synchronized (alarms) {
                    if (alarms.isEmpty()) {
                        System.out.println("No alarms yet.");
                    } else {
                        for (Alarm alarm : alarms) {
                            System.out.println(alarm.getScheduledTime() + " - " + alarm.getLabel());
                        }
                    }
                }
            } else if (choice.equals("4")) {
                synchronized (alarms) {
                    boolean foundHistory = false;

                    for (Alarm alarm : alarms) {
                        String outcome;
                        if (alarm.isConfirmed()) {
                            outcome = "Confirmed";
                        } else if (alarm.isMissed()) {
                            outcome = "Missed";
                        } else {
                            continue;
                        }

                        System.out.println(alarm.getScheduledTime() + " - "
                                + alarm.getLabel() + " - " + outcome);
                        foundHistory = true;
                    }

                    if (!foundHistory) {
                        System.out.println("No completed alarms yet.");
                    }
                }
            } else if (choice.equals("3")) {
                System.out.println("Goodbye!");
                break;

            } else {
                System.out.println("Please enter 1, 2, 3, or 4.");
            }
        }
    }

    // A false result tells the menu that terminal input has ended
    private static boolean createAlarm(BufferedReader br, ArrayList<Alarm> alarms, File saveFile) throws IOException {
        System.out.print("Enter alarm label: ");
        String label = br.readLine();
        if (label == null) {
            return false;
        }
        label = label.trim();
        // A pipe in the label would split it into extra fields when the alarm is loaded.
        if (label.isEmpty() || label.contains("|")) {
            System.out.println("Enter a label that is not blank and does not contain |.");
            return true;
        }
        System.out.print("Enter partner phone number: ");
        String partnerPhoneNumber = br.readLine();
        if (partnerPhoneNumber == null) {
            return false;
        }
        partnerPhoneNumber = partnerPhoneNumber.trim();
        String digits = partnerPhoneNumber.replace("-", "");

        boolean validPhoneNumber = digits.length() == 10
                && (partnerPhoneNumber.length() == 10
                    || (partnerPhoneNumber.length() == 12
                        && partnerPhoneNumber.charAt(3) == '-'
                        && partnerPhoneNumber.charAt(7) == '-'));

        for (int i = 0; i < digits.length(); i++) {
            char digit = digits.charAt(i);
            if (digit < '0' || digit > '9') {
                validPhoneNumber = false;
            }
        }

        if (!validPhoneNumber) {
            System.out.println("Enter 10 digits, with or without dashes like 202-555-0100.");
            return true;
        }
        System.out.print("Enter alarm date and time (YYYY-MM-DDTHH:MM): ");
        String dateTimeInput = br.readLine();
        if (dateTimeInput == null) {
            return false;
        }
        try {
            LocalDateTime scheduledTime = LocalDateTime.parse(dateTimeInput);

            if (scheduledTime.isAfter(LocalDateTime.now())) {
                Alarm alarm = new Alarm(scheduledTime, label, partnerPhoneNumber);

                synchronized (alarms) {
                    alarms.add(alarm);
                    saveAlarms(alarms, saveFile);
                }

                System.out.println("Alarm created: " + alarm.getLabel());
            } else {
                System.out.println("Choose a date and time in the future.");
            }
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date or time. Use YYYY-MM-DDTHH:MM.");
        }
        return true;
    }

    private static Clip loadAlarmSound() {
        try {
            AudioInputStream sound =
                    AudioSystem.getAudioInputStream(new File("sounds/alarm.wav"));
            Clip clip = AudioSystem.getClip();
            clip.open(sound);
            sound.close();
            return clip;
        } catch (Exception e) {
            System.out.println("Could not load the alarm sound: " + e.getMessage());
            return null;
        }
    }

    private static void saveAlarms(ArrayList<Alarm> alarms, File saveFile) {
        try {
            saveFile.getParentFile().mkdirs();
            PrintWriter writer = new PrintWriter(saveFile);

            for (Alarm alarm : alarms) {
                String status = "false";
                if (alarm.isConfirmed()) {
                    status = "true";
                } else if (alarm.isMissed()) {
                    status = "missed";
                }

                writer.println(alarm.getScheduledTime() + "|"
                        + alarm.getLabel() + "|"
                        + alarm.getPartnerPhoneNumber() + "|"
                        + status);
            }

            writer.close();
            if (writer.checkError()) {
                System.out.println("Could not save all alarms.");
            }
        } catch (IOException e) {
            System.out.println("Could not save alarms: " + e.getMessage());
        }
    }
}
