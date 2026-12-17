package eapli.aisafe.usermanagement.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AISafeDomainTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureDomainCannotBeBlank() {
        // Arrange
        final String invalid = "   ";

        // Act
        new AISafeDomain(invalid);
    }

    @Test
    public void ensureDomainIsNormalized() {
        // Arrange
        final String raw = " Email.Local ";

        // Act
        final AISafeDomain subject = new AISafeDomain(raw);

        // Assert
        assertEquals("email.local", subject.identity());
    }
}
