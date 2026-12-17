package eapli.aisafe.countrymanagement.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ITUCodeTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeNull() {
        new ITUCode(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeEmpty() {
        new ITUCode("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCannotBeBlank() {
        new ITUCode("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureMustHaveExactlyTwoLetters() {
        new ITUCode("PRT");
    }

    @Test
    public void ensureNormalizesToUppercase() {
        final ITUCode subject = new ITUCode("pt");
        assertEquals("PT", subject.code());
    }

    @Test
    public void ensureValidCodeIsInstantiated() {
        final ITUCode subject = new ITUCode("PT");
        assertNotNull(subject);
        assertEquals("PT", subject.toString());
    }
}

