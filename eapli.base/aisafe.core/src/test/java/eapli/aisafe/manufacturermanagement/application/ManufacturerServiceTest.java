package eapli.aisafe.manufacturermanagement.application;

import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.domain.CountryName;
import eapli.aisafe.countrymanagement.repositories.CountryRepository;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ManufacturerServiceTest {

    private ManufacturerRepository manufacturerRepository;
    private CountryRepository countryRepository;
    private TransactionalContext tx;
    private ManufacturerService service;

    @Before
    public void setUp() {
        // Arrange
        manufacturerRepository = mock(ManufacturerRepository.class);
        countryRepository = mock(CountryRepository.class);
        tx = mock(TransactionalContext.class);
        service = new ManufacturerService(manufacturerRepository, countryRepository, tx);
    }

    @Test
    public void ensureManufacturerIsRegistered() {
        // Arrange
        final Country country = mock(Country.class);
        when(country.identity()).thenReturn(1L);
        when(manufacturerRepository.findByName(any(ManufacturerName.class))).thenReturn(Optional.empty());
        when(countryRepository.findByName(any(CountryName.class))).thenReturn(Optional.of(country));
        when(manufacturerRepository.save(any(Manufacturer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        final Manufacturer subject = service.registerManufacturer("Rolls-Royce", "Portugal");

        // Assert
        assertNotNull(subject);
        assertEquals("Rolls-Royce", subject.name().toString());
        assertEquals(country, subject.country());
        verify(tx).beginTransaction();
        verify(tx).commit();
        verify(tx).close();
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureManufacturerRejectsInvalidName() {
        // Arrange & Act
        try {
            service.registerManufacturer(" ", "Portugal");
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx, atLeastOnce()).rollback();
            verify(tx).close();
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureManufacturerRejectsUnknownCountry() {
        // Arrange
        when(manufacturerRepository.findByName(any(ManufacturerName.class))).thenReturn(Optional.empty());
        when(countryRepository.findByName(any(CountryName.class))).thenReturn(Optional.empty());

        // Act
        try {
            service.registerManufacturer("Rolls-Royce", "Portugal");
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx, atLeastOnce()).rollback();
            verify(tx).close();
        }
    }

    @Test(expected = IllegalStateException.class)
    public void ensureManufacturerRejectsDuplicateName() {
        // Arrange
        final Country country = mock(Country.class);
        when(manufacturerRepository.findByName(any(ManufacturerName.class)))
                .thenReturn(Optional.of(Manufacturer.create("Rolls-Royce", country)));

        // Act
        try {
            service.registerManufacturer("Rolls-Royce", "Portugal");
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx, atLeastOnce()).rollback();
            verify(tx, never()).commit();
            verify(tx).close();
        }
    }

    @Test(expected = RuntimeException.class)
    public void ensureManufacturerRollsBackWhenSaveFails() {
        // Arrange
        final Country country = mock(Country.class);
        when(country.identity()).thenReturn(1L);
        when(manufacturerRepository.findByName(any(ManufacturerName.class))).thenReturn(Optional.empty());
        when(countryRepository.findByName(any(CountryName.class))).thenReturn(Optional.of(country));
        when(manufacturerRepository.save(any(Manufacturer.class))).thenThrow(new RuntimeException("Simulated concurrent save failure"));

        // Act
        try {
            service.registerManufacturer("Rolls-Royce", "Portugal");
        } finally {
            // Assert
            verify(tx).beginTransaction();
            verify(tx, atLeastOnce()).rollback();
            verify(tx, never()).commit();
            verify(tx).close();
        }
    }
}
