package eapli.aisafe.enginemodelmanagement.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class EngineModelNameTest {

    @Test
    public void ensureEngineModelNameIsTrimmedButCaseIsPreserved() {
        // Arrange & Act
        final EngineModelName subject = new EngineModelName(" Trent XWB ");

        // Assert
        assertEquals("Trent XWB", subject.toString());
    }

    @Test
    public void ensureEngineModelNameEqualityIsCaseInsensitive() {
        // Arrange
        final EngineModelName first = new EngineModelName("Trent XWB");
        final EngineModelName second = new EngineModelName(" trent xwb ");

        // Act & Assert
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void ensureDifferentEngineModelNamesAreNotEqual() {
        // Arrange
        final EngineModelName first = new EngineModelName("Trent XWB");
        final EngineModelName second = new EngineModelName("GE9X");

        // Act & Assert
        assertNotEquals(first, second);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEngineModelNameRejectsNull() {
        // Arrange & Act
        new EngineModelName(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEngineModelNameRejectsBlank() {
        // Arrange & Act
        new EngineModelName("   ");
    }
}
