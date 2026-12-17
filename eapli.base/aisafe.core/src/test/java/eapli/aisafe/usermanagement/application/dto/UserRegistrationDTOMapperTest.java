package eapli.aisafe.usermanagement.application.dto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import eapli.framework.infrastructure.authz.domain.model.Role;
import org.junit.Test;

public class UserRegistrationDTOMapperTest {

    @Test
    public void ensureToDTOMapsAllFieldsToUserRegistrationDTO() {
        // Arrange
        final List<SkillAssessmentDTO> skills = List.of(new SkillAssessmentDTO("IFR", LocalDate.now().minusDays(1)));

        // Act
        final UserRegistryDTO dto = UserRegistrationDTOMapper.toDTO(
                "mapper.user",
                "Password1",
                "Mapper",
                "User",
                "mapper.user@email.local",
                "+351912345678",
                Role.valueOf("ADMIN"),
                skills,
                LocalDate.now().plusDays(1));

        // Assert
        assertNotNull(dto);
        assertEquals("mapper.user", dto.username());
        assertEquals("Password1", dto.password());
        assertEquals("Mapper", dto.firstName());
        assertEquals("User", dto.lastName());
        assertEquals("mapper.user@email.local", dto.email());
        assertEquals("+351912345678", dto.phone());
        assertEquals("ADMIN", dto.role());
        assertEquals(1, dto.skillAssessments().size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void ensureToDTOCreatesImmutableSkillsListInDTO() {
        // Arrange
        final List<SkillAssessmentDTO> mutableSkills = new ArrayList<>();
        mutableSkills.add(new SkillAssessmentDTO("IFR", LocalDate.now().minusDays(1)));

        final UserRegistryDTO dto = UserRegistrationDTOMapper.toDTO(
                "mapper.user2",
                "Password1",
                "Mapper",
                "User",
                "mapper.user2@email.local",
                "+351912345678",
                Role.valueOf("ADMIN"),
                mutableSkills,
                LocalDate.now().plusDays(1));

        // Act
        dto.skillAssessments().add(new SkillAssessmentDTO("VFR", LocalDate.now().minusDays(5)));
    }

    @Test(expected = NullPointerException.class)
    public void ensureToDTORejectsNullRole() {
        // Act
        UserRegistrationDTOMapper.toDTO(
                "mapper.user3",
                "Password1",
                "Mapper",
                "User",
                "mapper.user3@email.local",
                "+351912345678",
                null,
                List.of(new SkillAssessmentDTO("IFR", LocalDate.now().minusDays(1))),
                LocalDate.now().plusDays(1));
    }
}
