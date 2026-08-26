package com.roadToPrs.main.service;

import com.roadToPrs.main.client.dto.WcifDtos.*;
import com.roadToPrs.main.model.Models.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class WcaSyncService {

    public List<FullPerson> extractResultsForCompetitors(WcifCompetition wcif, List<PollEntry> predictions) {
        if (wcif == null || wcif.persons() == null || predictions == null) {
            return Collections.emptyList();
        }

        return predictions.stream()
                .map(pollEntry -> {
                    Optional<WcifPerson> matchedPerson = wcif.persons().stream()
                            .filter(p -> "Sí | Yes".equalsIgnoreCase(pollEntry.hasWcaId())
                                    ? Objects.equals(pollEntry.wcaId(), p.wcaId())
                                    : pollEntry.name().equalsIgnoreCase(p.name()))
                            .findFirst();

                    return matchedPerson.map(person -> {
                        Map<String, WcifResult> eventResults = new HashMap<>();

                        if (wcif.events() != null && person.registrantId() != null) {
                            for (WcifEvent event : wcif.events()) {
                                if (event.rounds() == null) continue;

                                for (WcifRound round : event.rounds()) {
                                    if (round.results() == null) continue;

                                    round.results().stream()
                                            .filter(r -> person.registrantId().equals(r.personId()))
                                            .findFirst()
                                            .ifPresent(result -> {
                                                // Guarda o actualiza con las mejores marcas del competidor en el evento
                                                eventResults.merge(event.id(), result, (oldRes, newRes) ->
                                                        new WcifResult(
                                                                person.registrantId(),
                                                                getBetterTime(oldRes.best(), newRes.best()),
                                                                getBetterTime(oldRes.average(), newRes.average())
                                                        )
                                                );
                                            });
                                }
                            }
                        }

                        return new FullPerson(pollEntry, person, eventResults);
                    });
                })
                .flatMap(Optional::stream)
                .toList();
    }

    private Integer getBetterTime(Integer time1, Integer time2) {
        if (time1 == null) return time2;
        if (time2 == null) return time1;

        boolean valid1 = time1 > 0;
        boolean valid2 = time2 > 0;

        // Si ambos son tiempos/resultados válidos, el menor es el mejor
        if (valid1 && valid2) {
            return Math.min(time1, time2);
        }
        // Si solo uno es válido, se prioriza sobre DNF/DNS/Skipped
        if (valid1) return time1;
        if (valid2) return time2;

        // Si ninguno es válido (ej. -1 vs -2), se prioriza DNF (-1) sobre DNS (-2) y 0
        return Math.max(time1, time2);
    }
}