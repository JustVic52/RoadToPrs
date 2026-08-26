package com.roadToPrs.main.service;
import com.roadToPrs.main.client.dto.WcifDtos.*;
import com.roadToPrs.main.model.Models.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ScoringService {

    public List<LeaderboardEntry> calculateRanking(List<FullPerson> actualResults) {
        List<LeaderboardEntry> leaderboard = new ArrayList<>();

        for (FullPerson person : actualResults) {
            PollEntry poll = person.pollEntry();
            WcifPerson wcifInfo = person.wcifInfo();
            Map<String, WcifResult> compResults = person.results();

            List<WcifPersonalBest> previousPbs = wcifInfo.personalBests() != null
                    ? wcifInfo.personalBests()
                    : Collections.emptyList();

            double score = 0.0;

            // Procesar predicciones de Single
            if (poll.predictedSingles() != null) {
                for (String eventId : poll.predictedSingles()) {
                    if (eventId == null || eventId.isBlank()) continue;
                    score += evaluatePrediction(eventId, "single", previousPbs, compResults);
                }
            }

            // Procesar predicciones de Average
            if (poll.predictedAverages() != null) {
                for (String eventId : poll.predictedAverages()) {
                    if (eventId == null || eventId.isBlank()) continue;
                    score += evaluatePrediction(eventId, "average", previousPbs, compResults);
                }
            }

            leaderboard.add(new LeaderboardEntry(poll.name(), score));
        }

        leaderboard.sort((a, b) -> Double.compare(b.totalScore(), a.totalScore()));
        return leaderboard;
    }

    private double evaluatePrediction(String eventId, String type, List<WcifPersonalBest> previousPbs, Map<String, WcifResult> compResults) {
        WcifResult actualResult = compResults.get(eventId);
        Integer achievedTime = null;

        if (actualResult != null) {
            achievedTime = "single".equalsIgnoreCase(type) ? actualResult.best() : actualResult.average();
        }

        // Si no compitió, o el resultado fue DNF (-1), DNS (-2) o Skipped (0) -> No se cumplió el PR
        if (achievedTime == null || achievedTime <= 0) {
            return -1.0;
        }

        // Buscar si ya existía una marca previa en la categoría y tipo
        Optional<WcifPersonalBest> previousPb = previousPbs.stream()
                .filter(pb -> eventId.equalsIgnoreCase(pb.eventId()) && type.equalsIgnoreCase(pb.type()))
                .findFirst();

        if (previousPb.isEmpty() || previousPb.get().best() == null || previousPb.get().best() <= 0) {
            // Nueva categoría: primer tiempo válido es siempre PR -> +1.5 puntos
            return 1.5;
        }

        Integer previousBest = previousPb.get().best();

        // Si el tiempo conseguido es menor o igual al PR previo (incluye empate) -> +3.0 puntos
        if (achievedTime <= previousBest) {
            return 3.0;
        } else {
            // No igualó ni batió su PR previo -> -1.0 punto
            return -1.0;
        }
    }
}