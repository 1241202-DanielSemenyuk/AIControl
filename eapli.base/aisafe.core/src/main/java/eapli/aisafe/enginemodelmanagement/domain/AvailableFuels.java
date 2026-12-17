package eapli.aisafe.enginemodelmanagement.domain;

import eapli.aisafe.util.TextNormalizer;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Catalog of available fuels in the system.
 * <p>
 * This is an in-memory repository for {@link FuelSpecification} objects.
 */
public final class AvailableFuels {

    private static final Map<String, FuelSpecification> FUELS_BY_NAME = new HashMap<>();

    static {
        register("JET A-1", 0.804, 43.15);
        register("AVGAS", 0.720, 44.65);
        register("SAF", 0.765, 43.00);
    }

    private AvailableFuels() {
    }

    /**
     * Registers a new fuel specification in the catalog.
     *
     * @param name           the name of the fuel.
     * @param density        the density of the fuel.
     * @param specificEnergy the specific energy of the fuel.
     */
    public static void register(final String name, final double density, final double specificEnergy) {
        final FuelSpecification fuel = new FuelSpecification(name, density, specificEnergy);
        FUELS_BY_NAME.put(TextNormalizer.lowerTrim(fuel.name()), fuel);
    }

    /**
     * Returns all registered fuel specifications.
     *
     * @return a collection of fuel specifications.
     */
    public static Collection<FuelSpecification> values() {
        return FUELS_BY_NAME.values();
    }

    /**
     * Finds a fuel specification by its name.
     *
     * @param name the name of the fuel.
     * @return an Optional containing the fuel specification if found.
     */
    public static Optional<FuelSpecification> findByName(final String name) {
        return Optional.ofNullable(FUELS_BY_NAME.get(TextNormalizer.lowerTrim(name)));
    }

    /**
     * Required lookup of a fuel specification by name.
     *
     * @param name the name of the fuel.
     * @return the fuel specification.
     * @throws IllegalArgumentException if the fuel does not exist.
     */
    public static FuelSpecification requireByName(final String name) {
        return findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Fuel does not exist: " + name));
    }
}
