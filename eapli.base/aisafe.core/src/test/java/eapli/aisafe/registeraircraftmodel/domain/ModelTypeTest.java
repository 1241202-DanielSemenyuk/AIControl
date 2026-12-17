package eapli.aisafe.registeraircraftmodel.domain;

import org.junit.Test;

public class ModelTypeTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeNull() {
        // Arrange & Act
        new ModelType(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeEmpty() {
        // Arrange & Act
        new ModelType(" ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotExceedMaxLength() {
        // Arrange & Act
        new ModelType("123456789012345678901234567890123456789012345678901234567890");
    }

    @Test
    public void ensureValidModelTypeIsInstantiated() {
        // Arrange & Act
        new ModelType("Commercial");
    }
}

