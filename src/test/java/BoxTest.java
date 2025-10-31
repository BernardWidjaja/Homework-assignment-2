import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class BoxTest {

    private Box box;

    @BeforeEach
    void setUp() {
        box = new Box("B1", "10", "Electronics");
    }

    @Test
    void testBoxInitialization() {
        assertEquals("B1", box.getId(), "Box ID should match");
        assertEquals("10", box.toString().contains("10") ? "10" : "", "Weight should be set correctly");
        assertEquals("Electronics", box.toString().contains("Electronics") ? "Electronics" : "", "Content should match");
    }

    @Test
    void testSetPositionUpdatesCoordinates() {
        box.setPosition(5, 8);
        assertEquals(5, box.getRow(), "Row should update correctly");
        assertEquals(8, box.getColumn(), "Column should update correctly");
    }

    @Test
    void testSetPositionHandlesNullPositionGracefully() {
        // Force null position to simulate the exception
        try {
            java.lang.reflect.Field positionField = Box.class.getSuperclass().getDeclaredField("position");
            positionField.setAccessible(true);
            positionField.set(box, null);
        } catch (Exception e) {
            fail("Failed to nullify position field for test setup");
        }

        assertDoesNotThrow(() -> box.setPosition(3, 4), 
            "setPosition() should handle null position without throwing an exception");
    }

    @Test
    void testToStringContainsAllInfo() {
        String result = box.toString();
        assertTrue(result.contains("B1"), "toString() should include box ID");
        assertTrue(result.contains("10"), "toString() should include box weight");
        assertTrue(result.contains("Electronics"), "toString() should include box content");
    }

    @Test
    void testDisplayInfoRunsWithoutError() {
        assertDoesNotThrow(() -> box.displayInfo(), 
            "displayInfo() should run without throwing any exceptions");
    }
}
