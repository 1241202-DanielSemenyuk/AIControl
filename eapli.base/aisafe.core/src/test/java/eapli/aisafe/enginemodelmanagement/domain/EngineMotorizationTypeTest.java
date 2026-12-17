package eapli.aisafe.enginemodelmanagement.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class EngineMotorizationTypeTest {

    @Test
    public void ensureDisplayNameIsReturned() {
        // Arrange & Act & Assert
        assertEquals("RAM JET", EngineMotorizationType.RAM_JET.displayName());
    }

    @Test
    public void ensureEnumCanStillBeResolvedFromLegacyText() {
        // Arrange & Act
        final EngineMotorizationType subject = EngineMotorizationType.from("ram jet");

        // Assert
        assertEquals(EngineMotorizationType.RAM_JET, subject);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureEnumRejectsUnknownText() {
        // Arrange & Act
        EngineMotorizationType.from("warp drive");
    }
}
