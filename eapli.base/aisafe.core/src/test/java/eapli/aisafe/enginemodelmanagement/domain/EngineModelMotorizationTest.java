package eapli.aisafe.enginemodelmanagement.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class EngineModelMotorizationTest {

    @Test
    public void ensureMotorizationCanBeCreatedFromEnum() {
        // Arrange & Act
        final EngineModelMotorization subject = new EngineModelMotorization(EngineMotorizationType.TURBOFAN);

        // Assert
        assertEquals("TURBOFAN", subject.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureMotorizationRejectsNullEnum() {
        // Arrange & Act
        new EngineModelMotorization(null);
    }
}
