package eapli.aisafe.usermanagement.application.dto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.time.LocalDate;
import java.util.List;

import org.junit.Test;

public class UserRegistryDTOTest {

    @Test(expected = IllegalArgumentException.class)
    public void ensureRegistrationRejectsNoRole() {
        new UserRegistryDTO("u1", "Password1", "A", "B", "a@aisafe.local", null,
                "+351912345678", List.of(), LocalDate.now().plusDays(1));
    }

    @Test
    public void ensureRegistrationKeepsSingleSelectedRole() {
        final UserRegistryDTO dto = new UserRegistryDTO(
                "u3", "Password1", "A", "B", "a@aisafe.local", " ADMIN ",
                "+351912345678",
                List.of(new SkillAssessmentDTO("Skill", LocalDate.now().minusDays(1))),
                LocalDate.now().plusDays(1));

        assertEquals("ADMIN", dto.role());
        assertEquals(1, dto.skillAssessments().size());
    }

    @Test
    public void ensureNullSkillsResultsInEmptyList() {
        final UserRegistryDTO dto = new UserRegistryDTO(
                "u4", "Password1", "A", "B", "a@aisafe.local", "ADMIN",
                "+351912345678", null, LocalDate.now().plusDays(1));

        assertNotNull(dto.skillAssessments());
        assertEquals(0, dto.skillAssessments().size());
    }
}
