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

public class EcoPointsRecyclingTrackerTest {

    // Streams to save and restore standard input/output
    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream testOut;

    @BeforeEach
    void setUp() throws Exception {
        // Redirect System.out to capture output string
        testOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(testOut));

        // Clean up any existing saved state file before each test
        File dataFile = new File("households.ser");
        if (dataFile.exists()) {
            dataFile.delete();
        }

        // Reset the static 'households' Map in EcoPointsRecyclingTracker via Reflection
        Field householdsField = EcoPointsRecyclingTracker.class.getDeclaredField("households");
        householdsField.setAccessible(true);
        Map<?, ?> map = (Map<?, ?>) householdsField.get(null);
        map.clear();
    }

    @AfterEach
    void tearDown() {
        // Restore original System.in and System.out
        System.setIn(originalIn);
        System.setOut(originalOut);

        // Clean up test file generated during testing
        File dataFile = new File("households.ser");
        if (dataFile.exists()) {
            dataFile.delete();
        }
    }

    /**
     * Helper method to feed simulated keyboard inputs into the application's
     * Scanner.
     */
    private void provideInput(String input) throws Exception {
        ByteArrayInputStream testIn = new ByteArrayInputStream(input.getBytes());
        System.setIn(testIn);

        // Re-initialize the static Scanner instance inside EcoPointsRecyclingTracker
        Field scannerField = EcoPointsRecyclingTracker.class.getDeclaredField("scanner");
        scannerField.setAccessible(true);
        scannerField.set(null, new Scanner(System.in));
    }

    @Test
    void testRegisterHouseholdSuccessfully() throws Exception {
        // Option 1 (Register), ID: H1, Name: John Doe, Address: 123 Green St, Option 6
        // (Exit)
        String simulatedInputs = String.join("\n",
                "1",
                "H1",
                "John Doe",
                "123 Green St",
                "6") + "\n";

        provideInput(simulatedInputs);

        // Run application
        EcoPointsRecyclingTracker.main(new String[] {});

        String output = testOut.toString();

        // Verify output assertions
        assertTrue(output.contains("Household registered successfully"), "Should confirm successful registration");
        assertTrue(output.contains("Data saved. Goodbye!"), "Should shut down gracefully");
    }

    @Test
    void testDuplicateHouseholdRegistration() throws Exception {
        // Try registering H1 twice
        String simulatedInputs = String.join("\n",
                "1", "H1", "John Doe", "123 Green St",
                "1", "H1", "Jane Doe", "456 Oak St",
                "6") + "\n";

        provideInput(simulatedInputs);

        EcoPointsRecyclingTracker.main(new String[] {});

        String output = testOut.toString();

        assertTrue(output.contains("Error: Household ID already exists."), "Should show duplicate error message");
    }

    @Test
    void testDisplayHouseholdsWhenEmpty() throws Exception {
        // Choose option 3 (Display Households) immediately, then 6 (Exit)
        String simulatedInputs = String.join("\n",
                "3",
                "6") + "\n";

        provideInput(simulatedInputs);

        EcoPointsRecyclingTracker.main(new String[] {});

        String output = testOut.toString();

        assertTrue(output.contains("No households registered."), "Should indicate empty database");
    }
}