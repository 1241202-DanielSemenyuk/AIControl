package eapli.aisafe.flight.imports.validation;

import eapli.aisafe.flight.imports.dto.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FlightPlanSemanticValidator {


    public ValidationResult validate(FlightPlanDTO dto) {
        ValidationResult result = new ValidationResult();
        if (dto == null) throw new IllegalArgumentException("Flight Plan DTO is null");

        validate_legs(dto.legs, dto.route, result);

        return result;
    }

    protected void validate_legs(List<LegDTO> legs, RouteDTO route, ValidationResult result) {
        if (legs == null || legs.isEmpty()) {
            result.addError("At least one leg is required.");
            return;
        }

        for (int i = 0; i < legs.size(); i++) {
            LegDTO leg = legs.get(i);
            String ctx = "Leg " + (i + 1);

            if (leg.departure != null) validateCalendarDate(leg.departure.date, ctx + " departure", result);
            if (leg.arrival != null) validateCalendarDate(leg.arrival.date, ctx + " arrival", result);

            validateFuel(leg.fuel.value, ctx, result);
            validateLegProfile(leg.flightProfile, ctx, result);
            validateLegSegments(leg, ctx, result);
            validateLegChronology(leg, ctx, result);
        }
        validateLegAirportNotRevisited(legs, result);
        validateLegSequence(legs, result);
        validateRouteCoherence(legs, route, result);
        validateRouteChronology(route, result);
    }

    private void validateLegChronology(LegDTO leg, String ctx, ValidationResult result) {
        if (leg.departure != null && leg.arrival != null && leg.departure.date != null && leg.arrival.date != null) {
            try {
                LocalDateTime dep = LocalDateTime.parse(leg.departure.date.replace(" ", "T"));
                LocalDateTime arr = LocalDateTime.parse(leg.arrival.date.replace(" ", "T"));
                if (!dep.isBefore(arr)) {
                    result.addError(ctx + ": departure time '" + leg.departure.date + "' must precede arrival time '" + leg.arrival.date + "'.");
                }
            } catch (DateTimeParseException e) {
                // already reported
            }
        }
    }

    private void validateRouteChronology(RouteDTO route, ValidationResult result) {
        if (route != null && route.departure != null && route.arrival != null && route.departure.date != null && route.arrival.date != null) {
            try {
                LocalDateTime dep = LocalDateTime.parse(route.departure.date.replace(" ", "T"));
                LocalDateTime arr = LocalDateTime.parse(route.arrival.date.replace(" ", "T"));
                if (!dep.isBefore(arr)) {
                    result.addError("Route: departure time '" + route.departure.date + "' must precede arrival time '" + route.arrival.date + "'.");
                }
            } catch (DateTimeParseException e) {
                // already reported
            }
        }
    }

    private void validateCalendarDate(String dateStr, String ctx, ValidationResult result) {
        if (dateStr == null) return;
        try {
            LocalDateTime.parse(dateStr.replace(" ", "T"));
        } catch (DateTimeParseException e) {
            result.addError(ctx + ": invalid date format or calendar value.");
        }
    }

    private void validateLegProfile(FlightProfileDTO profile, String ctx, ValidationResult result) {
        if (profile == null) return;
        if (profile.climb != null) {
            for (ProfilePointDTO p : profile.climb) validateProfilePoint(p, ctx + " climb", result);
        }
        if (profile.descend != null) {
            for (ProfilePointDTO p : profile.descend) validateProfilePoint(p, ctx + " descend", result);
        }
        if (profile.cruise != null && profile.cruise.speed != null) {
            if (profile.cruise.speed.value != null && profile.cruise.speed.value < 0) {
                result.addError(ctx + " cruise: speed must be positive.");
            }
        }
    }

    private void validateProfilePoint(ProfilePointDTO p, String ctx, ValidationResult result) {
        if (p == null) return;
        if (p.altitude != null && p.altitude.value != null && p.altitude.value < 0) {
            result.addError(ctx + ": altitude must be positive.");
        }
        if (p.width != null && p.width < 0) {
            result.addError(ctx + ": width must be positive.");
        }
        if (p.speed != null && p.speed.value != null && p.speed.value < 0) {
            result.addError(ctx + ": speed must be positive.");
        }
    }

    protected void validateFuel(Double fuel, String context, ValidationResult result) {
        if (fuel == null) {
            result.addError(context + ": fuel is required.");
            return;
        }
        if (fuel <= 0) {
            result.addError(context + ": fuel quantity must be strictly positive.");
        }
    }


    private void validateLegAirportNotRevisited(List<LegDTO> legs, ValidationResult result) {
        Set<String> visitedAirports = new HashSet<>();

        if (legs == null) return;
        for (LegDTO leg : legs) {
            if (leg.departure != null && leg.departure.airport != null) {
                if (!visitedAirports.add(leg.departure.airport)) {
                    result.addError("loop detected: airport " + leg.departure.airport + " visited more than once.");
                }
            }
        }
        if (!legs.isEmpty()) {
            LegDTO lastLeg = legs.get(legs.size() - 1);
            if (lastLeg.arrival != null && lastLeg.arrival.airport != null) {
                if (!visitedAirports.add(lastLeg.arrival.airport)) {
                    result.addError("loop detected: airport " + lastLeg.arrival.airport + " visited more than once.");
                }
            }
        }
    }


    protected void validateLegSequence(List<LegDTO> legs, ValidationResult result) {


        for (int i = 0; i < legs.size() - 1; i++) {
            LegDTO current = legs.get(i);
            LegDTO next    = legs.get(i + 1);
            String ctx = "Leg " + (i + 1) + " → Leg " + (i + 2);

            if (current.arrival != null && current.arrival.airport != null
                    && next.departure != null && next.departure.airport != null) {
                if (!current.arrival.airport.equals(next.departure.airport)) {
                    result.addError(ctx + ": arrival airport '" + current.arrival.airport + "' does not match next departure airport '"
                            + next.departure.airport + "'.");
                }
            }

            if (current.arrival != null && current.arrival.date != null
                    && next.departure != null && next.departure.date != null) {
                try {
                    LocalDateTime arrivalTime   = LocalDateTime.parse(current.arrival.date.replace(" ", "T"));
                    LocalDateTime departureTime = LocalDateTime.parse(next.departure.date.replace(" ", "T"));
                    if (!arrivalTime.isBefore(departureTime)) {
                        result.addError(ctx + ": arrival time '" + current.arrival.date
                                + "' must precede next departure time '" + next.departure.date + "'.");
                    }
                } catch (DateTimeParseException e) {
                    // already reported by validateLegDates
                }
            }
        }
    }

    protected void validateRouteCoherence(List<LegDTO> legs, RouteDTO route, ValidationResult result) {
        if (route == null) return;

        LegDTO firstLeg = legs.get(0);
        LegDTO lastLeg  = legs.get(legs.size() - 1);

        if (route.departure != null && firstLeg.departure != null) {
            if (!route.departure.airport.equals(firstLeg.departure.airport)) {
                result.addError("Route origin '" + route.departure.airport
                        + "' must match first leg departure airport '"
                        + firstLeg.departure.airport + "'.");
            }
        }
        if (route.arrival != null && lastLeg.arrival != null) {
            if (!route.arrival.airport.equals(lastLeg.arrival.airport)) {
                result.addError("Route destination '" + route.arrival.airport
                        + "' must match last leg arrival airport '"
                        + lastLeg.arrival.airport + "'.");
            }
        }
    }

    private void validateLegSegments(LegDTO leg, String legCtx, ValidationResult result) {
        if (leg.segments == null || leg.segments.isEmpty()) {
            result.addError(legCtx + ": must contain at least one segment.");
            return;
        }

        for (int i = 0; i < leg.segments.size(); i++) {
            SegmentDTO segment = leg.segments.get(i);
            String ctx = legCtx + ", Segment " + (i + 1);
            validateSegment(segment, ctx, result);
        }

        validateSegmentContinuity(leg.segments, legCtx, result);
    }

    protected void validateSegment(SegmentDTO segment, String context, ValidationResult result) {
        if (segment == null) {
            result.addError(context + ": segment is null.");
            return;
        }

        validateCoordinate(segment.start, context + " start", result);
        validateCoordinate(segment.end,   context + " end",   result);

        if (segment.start == null || segment.end == null) return;

        boolean sameLatLon = Double.compare(segment.start.latitude,  segment.end.latitude)  == 0 &&
                        Double.compare(segment.start.longitude, segment.end.longitude) == 0;

        boolean sameAltitude = false;
        if (segment.start.altitude != null && segment.end.altitude != null
                && segment.start.altitude.value != null && segment.end.altitude.value != null) {
            sameAltitude = Double.compare(segment.start.altitude.value, segment.end.altitude.value) == 0;
        }

        if (sameLatLon && sameAltitude) {
            result.addError(context + ": start and end coordinates are identical.");
        }
    }

    protected void validateCoordinate(CoordinateDTO coord, String context, ValidationResult result) {
        if (coord == null) return;

        if (coord.latitude == null) {
            result.addError(context + ": latitude is required.");
        } else if (coord.latitude < -90.0 || coord.latitude > 90.0) {
            result.addError(context + ": latitude " + coord.latitude
                    + " is out of range [-90, 90].");
        }

        if (coord.longitude == null) {
            result.addError(context + ": longitude is required.");
        } else if (coord.longitude < -180.0 || coord.longitude > 180.0) {
            result.addError(context + ": longitude " + coord.longitude
                    + " is out of range [-180, 180].");
        }

        if (coord.altitude != null && coord.altitude.value != null && coord.altitude.value < 0) {
            result.addError(context + ": altitude must be positive.");
        }
    }

    protected void validateSegmentContinuity(List<SegmentDTO> segments,
                                             String legCtx, ValidationResult result) {
        for (int i = 0; i < segments.size() - 1; i++) {
            SegmentDTO current = segments.get(i);
            SegmentDTO next    = segments.get(i + 1);
            String ctx = legCtx + ": Segment " + (i + 1) + " → Segment " + (i + 2);

            if (current.end == null || next.start == null) continue;

            boolean latMatch = Double.compare(current.end.latitude,  next.start.latitude)  == 0;
            boolean lonMatch = Double.compare(current.end.longitude, next.start.longitude) == 0;

            if (!latMatch || !lonMatch) {
                result.addError(ctx + ": segment end ("
                        + current.end.latitude + ", " + current.end.longitude
                        + ") does not match next segment start ("
                        + next.start.latitude  + ", " + next.start.longitude + ").");
            }
        }
    }
}