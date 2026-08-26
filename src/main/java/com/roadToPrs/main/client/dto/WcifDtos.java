package com.roadToPrs.main.client.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

public class WcifDtos {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WcifCompetition(
            String id,
            List<WcifPerson> persons,
            List<WcifEvent> events
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WcifPerson(
            String registrantId,
            String name,
            String wcaId,
            List<WcifPersonalBest> personalBests
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WcifPersonalBest(
            String eventId,
            String type, // "single" o "average"
            Integer best // Tiempo en centésimas
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WcifEvent(
            String id,
            List<WcifRound> rounds
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WcifRound(
            String id,
            List<WcifResult> results
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WcifResult(
            String personId,
            Integer best,
            Integer average
    ) {}
}