import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class PetCareSchedulerTest {

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream testOut;

    @BeforeEach
    void setUp() throws Exception {
        // Capture console output
        testOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(testOut));

        // Delete saved data file if it exists
        File dataFile = new File("pets.ser");
        if (dataFile.exists()) {
            dataFile.delete();
        }

        // Reset the static 'pets' Map using reflection
        Field petsField = PetCareScheduler.class.getDeclaredField("pets");
        petsField.setAccessible(true);
        Map<?, ?> map = (Map<?, ?>) petsField.get(null);
        map.clear();
    }

    @AfterEach
    void tearDown() {
        // Restore standard I/O streams
        System.setIn(originalIn);
        System.setOut(originalOut);

        // Clean up generated data file
        File dataFile = new File("pets.ser");
        if (dataFile.exists()) {
            dataFile.delete();
        }
    }

    /**
     * Helper method to feed simulated inputs to Scanner
     */
    private void provideInput(String input) throws Exception {
        ByteArrayInputStream testIn = new ByteArrayInputStream(input.getBytes());
        System.setIn(testIn);

        Field scannerField = PetCareScheduler.class.getDeclaredField("scanner");
        scannerField.setAccessible(true);
        scannerField.set(null, new Scanner(System.in));
    }

    @Test
    void testRegisterPetSuccessfully() throws Exception {
        // Option 1 (Register), ID: P101, Name: Buddy, Species: Dog, Age: 3, Owner:
        // John, Contact: 555-0199, Option 6 (Exit)
        String inputs = String.join("\n",
                "1",
                "P101",
                "Buddy",
                "Dog",
                "3",
                "John Doe",
                "555-0199",
                "6") + "\n";

        provideInput(inputs);
        PetCareScheduler.main(new String[] {});

        String output = testOut.toString();
        assertTrue(output.contains("Pet registered successfully"), "Should confirm successful registration");
        assertTrue(output.contains("Data saved successfully. Goodbye!"), "Should save and exit cleanly");
    }

    @Test
    void testDuplicatePetRegistration() throws Exception {
        // Register P101 twice
        String inputs = String.join("\n",
                "1", "P101", "Buddy", "Dog", "3", "John", "555-0199",
                "1", "P101", "Max", "Cat", "2", "Jane", "555-0200",
                "6") + "\n";

        provideInput(inputs);
        PetCareScheduler.main(new String[] {});

        String output = testOut.toString();
        assertTrue(output.contains("Error: A pet with ID 'P101' already exists."), "Should reject duplicate pet ID");
    }

    @Test
    void testScheduleAppointmentForValidPet() throws Exception {
        // Register P101, Schedule Appointment (Vet Visit, future date), Exit
        String inputs = String.join("\n",
                "1", "P101", "Buddy", "Dog", "3", "John", "555-0199",
                "2", "P101", "Vet Visit", "2026-12-01 10:00", "Annual Checkup",
                "6") + "\n";

        provideInput(inputs);
        PetCareScheduler.main(new String[] {});

        String output = testOut.toString();
        assertTrue(output.contains("Appointment scheduled successfully for Buddy!"),
                "Should confirm scheduled appointment");
    }

    @Test
    void testDisplayRecordsWhenEmpty() throws Exception {
        // Option 3 (Display Records) -> Sub-option 'a' (All Pets), then Exit
        String inputs = String.join("\n",
                "3",
                "a",
                "6") + "\n";

        provideInput(inputs);
        PetCareScheduler.main(new String[] {});

        String output = testOut.toString();
        assertTrue(output.contains("No pets registered."), "Should indicate database is empty");
    }
}