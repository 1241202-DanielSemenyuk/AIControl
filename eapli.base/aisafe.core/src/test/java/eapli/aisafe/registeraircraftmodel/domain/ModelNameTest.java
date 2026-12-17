package eapli.aisafe.registeraircraftmodel.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ModelNameTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeNull() {
        // Arrange & Act
        new ModelName(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeEmpty() {
        // Arrange & Act
        new ModelName("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotExceedMaxLength() {
        // Arrange & Act
        new ModelName("1234567890123456789012345678901234567890123456789012345678901234567890123456");
    }

    @Test
    public void ensureValidModelNameIsInstantiated() {
        // Arrange
        final String expected = "A320neo";

        // Act
        final ModelName subject = new ModelName(expected);

        // Assert
        assertEquals(expected, subject.value());
    }
}

