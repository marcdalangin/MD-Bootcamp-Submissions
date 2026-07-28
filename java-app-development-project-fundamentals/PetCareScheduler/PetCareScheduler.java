import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Main application for the PetCare Scheduler console program.
 */
public class PetCareScheduler {

    private static final String DATA_FILE = "pets.ser";
    private static Scanner scanner = new Scanner(System.in);
    private static Map<String, Pet> pets = new HashMap<>();

    public static void main(String[] args) {
        loadDataFromFile();

        boolean running = true;
        while (running) {
            System.out.println("\n=== PetCare Scheduler Menu ===");
            System.out.println("1. Register Pet");
            System.out.println("2. Schedule Appointment");
            System.out.println("3. Display Records");
            System.out.println("4. Generate Reports");
            System.out.println("5. Save Data");
            System.out.println("6. Save and Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    registerPet();
                    break;
                case "2":
                    scheduleAppointment();
                    break;
                case "3":
                    displayRecordsMenu();
                    break;
                case "4":
                    generateReports();
                    break;
                case "5":
                    saveDataToFile();
                    break;
                case "6":
                    saveDataToFile();
                    running = false;
                    System.out.println("Data saved successfully. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please select an option between 1 and 6.");
            }
        }
    }

    // Task: Register a new pet
    private static void registerPet() {
        System.out.print("Enter Unique Pet ID: ");
        String id = scanner.nextLine().trim();

        if (pets.containsKey(id)) {
            System.out.println("Error: A pet with ID '" + id + "' already exists.");
            return;
        }

        if (id.isEmpty()) {
            System.out.println("Error: Pet ID cannot be empty.");
            return;
        }

        System.out.print("Enter Pet Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter Species/Breed: ");
        String speciesBreed = scanner.nextLine().trim();

        int age = -1;
        while (age < 0) {
            try {
                System.out.print("Enter Pet Age: ");
                age = Integer.parseInt(scanner.nextLine().trim());
                if (age < 0) {
                    System.out.println("Invalid age. Please enter a positive whole number.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Age must be an integer.");
            }
        }

        System.out.print("Enter Owner Name: ");
        String ownerName = scanner.nextLine().trim();

        System.out.print("Enter Owner Contact Info: ");
        String contactInfo = scanner.nextLine().trim();

        Pet newPet = new Pet(id, name, speciesBreed, age, ownerName, contactInfo);
        pets.put(id, newPet);

        System.out.println("Pet registered successfully on " + newPet.getRegistrationDate());
    }

    // Task: Schedule an appointment
    private static void scheduleAppointment() {
        System.out.print("Enter Pet ID: ");
        String id = scanner.nextLine().trim();

        Pet pet = pets.get(id);
        if (pet == null) {
            System.out.println("Error: Pet ID not found.");
            return;
        }

        // Validate appointment type
        List<String> validTypes = Arrays.asList("vet visit", "vaccination", "grooming", "checkup");
        String type = "";
        while (true) {
            System.out.print("Enter Appointment Type (Vet Visit / Vaccination / Grooming / Checkup): ");
            type = scanner.nextLine().trim();
            if (validTypes.contains(type.toLowerCase())) {
                break;
            }
            System.out.println("Invalid type. Please choose a valid appointment category.");
        }

        // Validate future date & time
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime appointmentTime = null;

        while (true) {
            try {
                System.out.print("Enter Date & Time (YYYY-MM-DD HH:MM, e.g., 2026-08-15 14:30): ");
                String inputDate = scanner.nextLine().trim();
                appointmentTime = LocalDateTime.parse(inputDate, formatter);

                if (appointmentTime.isBefore(LocalDateTime.now())) {
                    System.out.println("Error: Appointment date must be set in the future.");
                } else {
                    break;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use 'YYYY-MM-DD HH:MM'.");
            }
        }

        System.out.print("Enter Notes (optional, press Enter to skip): ");
        String notes = scanner.nextLine().trim();

        Appointment appointment = new Appointment(type, appointmentTime, notes);
        pet.addAppointment(appointment);

        System.out.println("Appointment scheduled successfully for " + pet.getName() + "!");
    }

    // Sub-menu to display various records
    private static void displayRecordsMenu() {
        System.out.println("\n--- Display Records Menu ---");
        System.out.println("a. Display All Registered Pets");
        System.out.println("b. Display All Appointments for a Specific Pet");
        System.out.println("c. Display Upcoming Appointments for All Pets");
        System.out.println("d. Display Past Appointment History for Each Pet");
        System.out.print("Choose an option (a-d): ");

        String option = scanner.nextLine().trim().toLowerCase();

        switch (option) {
            case "a":
                displayAllPets();
                break;
            case "b":
                displayAppointmentsForPet();
                break;
            case "c":
                displayUpcomingAppointmentsAll();
                break;
            case "d":
                displayPastAppointmentsHistory();
                break;
            default:
                System.out.println("Invalid selection.");
        }
    }

    private static void displayAllPets() {
        if (pets.isEmpty()) {
            System.out.println("No pets registered.");
            return;
        }
        System.out.println("\n--- Registered Pets ---");
        for (Pet p : pets.values()) {
            System.out.println(p);
        }
    }

    private static void displayAppointmentsForPet() {
        System.out.print("Enter Pet ID: ");
        String id = scanner.nextLine().trim();

        Pet pet = pets.get(id);
        if (pet == null) {
            System.out.println("Pet not found.");
            return;
        }

        System.out.println("\nAppointments for " + pet.getName() + " (ID: " + pet.getId() + "):");
        if (pet.getAppointments().isEmpty()) {
            System.out.println("No appointments scheduled.");
        } else {
            for (Appointment app : pet.getAppointments()) {
                System.out.println("- " + app);
            }
        }
    }

    private static void displayUpcomingAppointmentsAll() {
        System.out.println("\n--- Upcoming Appointments for All Pets ---");
        boolean foundAny = false;
        LocalDateTime now = LocalDateTime.now();

        for (Pet pet : pets.values()) {
            for (Appointment app : pet.getAppointments()) {
                if (app.getDateTime().isAfter(now)) {
                    System.out.println("Pet: " + pet.getName() + " (ID: " + pet.getId() + ") | " + app);
                    foundAny = true;
                }
            }
        }

        if (!foundAny) {
            System.out.println("No upcoming appointments found.");
        }
    }

    private static void displayPastAppointmentsHistory() {
        System.out.println("\n--- Past Appointment History ---");
        boolean foundAny = false;
        LocalDateTime now = LocalDateTime.now();

        for (Pet pet : pets.values()) {
            boolean headerPrinted = false;
            for (Appointment app : pet.getAppointments()) {
                if (app.getDateTime().isBefore(now)) {
                    if (!headerPrinted) {
                        System.out.println("Pet: " + pet.getName() + " (ID: " + pet.getId() + ")");
                        headerPrinted = true;
                    }
                    System.out.println("  - " + app);
                    foundAny = true;
                }
            }
        }

        if (!foundAny) {
            System.out.println("No past appointments found.");
        }
    }

    // Task: Generate analytical reports
    private static void generateReports() {
        if (pets.isEmpty()) {
            System.out.println("No records available to generate reports.");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextWeek = now.plusDays(7);
        LocalDateTime sixMonthsAgo = now.minusMonths(6);

        // Report 1: Appointments in the next 7 days
        System.out.println("\n==========================================");
        System.out.println(" REPORT 1: Upcoming Appointments (Next 7 Days)");
        System.out.println("==========================================");
        boolean upcomingFound = false;

        for (Pet pet : pets.values()) {
            for (Appointment app : pet.getAppointments()) {
                if (app.getDateTime().isAfter(now) && app.getDateTime().isBefore(nextWeek)) {
                    System.out.println("Pet: " + pet.getName() + " (ID: " + pet.getId() + ") | " + app);
                    upcomingFound = true;
                }
            }
        }

        if (!upcomingFound) {
            System.out.println("No appointments scheduled for the next week.");
        }

        // Report 2: Pets overdue for a vet visit (>6 months since last vet visit)
        System.out.println("\n==========================================");
        System.out.println(" REPORT 2: Pets Overdue for a Vet Visit");
        System.out.println("==========================================");
        boolean overdueFound = false;

        for (Pet pet : pets.values()) {
            LocalDateTime mostRecentVetVisit = null;

            for (Appointment app : pet.getAppointments()) {
                if (app.getType().equalsIgnoreCase("vet visit") && app.getDateTime().isBefore(now)) {
                    if (mostRecentVetVisit == null || app.getDateTime().isAfter(mostRecentVetVisit)) {
                        mostRecentVetVisit = app.getDateTime();
                    }
                }
            }

            // Overdue if registered > 6 months ago with NO vet visit, OR last vet visit was
            // > 6 months ago
            boolean registeredOverSixMonthsAgo = pet.getRegistrationDate().atStartOfDay().isBefore(sixMonthsAgo);
            boolean noVisitInSixMonths = (mostRecentVetVisit == null && registeredOverSixMonthsAgo);
            boolean lastVisitOverSixMonthsAgo = (mostRecentVetVisit != null
                    && mostRecentVetVisit.isBefore(sixMonthsAgo));

            if (noVisitInSixMonths || lastVisitOverSixMonthsAgo) {
                String lastVisitStr = (mostRecentVetVisit == null) ? "Never"
                        : mostRecentVetVisit.toLocalDate().toString();
                System.out.println("Pet ID: " + pet.getId() +
                        ", Name: " + pet.getName() +
                        ", Owner: " + pet.getOwnerName() +
                        ", Last Vet Visit: " + lastVisitStr);
                overdueFound = true;
            }
        }

        if (!overdueFound) {
            System.out.println("All pets are up to date with their vet visits!");
        }
    }

    // Task: File Serialization - Save
    private static void saveDataToFile() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(pets);
            System.out.println("Data saved to '" + DATA_FILE + "' successfully.");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // Task: File Deserialization - Load
    @SuppressWarnings("unchecked")
    private static void loadDataFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            System.out.println("No previous data file found. Starting fresh.");
            return;
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            pets = (Map<String, Pet>) in.readObject();
            System.out.println("Previous pet records successfully loaded.");
        } catch (FileNotFoundException e) {
            System.out.println("No saved data found.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading saved data: " + e.getMessage());
        }
    }
}