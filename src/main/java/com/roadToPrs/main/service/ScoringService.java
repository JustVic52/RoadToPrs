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

            double totalScore = 0.0;
            List<PredictionDetail> details = new ArrayList<>();

            if (poll.predictedSingles() != null) {
                for (String eventId : poll.predictedSingles()) {
                    if (eventId == null || eventId.isBlank()) continue;
                    PredictionDetail detail = evaluatePrediction(eventId, "single", previousPbs, compResults);
                    details.add(detail);
                    totalScore += detail.score();
                }
            }

            if (poll.predictedAverages() != null) {
                for (String eventId : poll.predictedAverages()) {
                    if (eventId == null || eventId.isBlank()) continue;
                    PredictionDetail detail = evaluatePrediction(eventId, "average", previousPbs, compResults);
                    details.add(detail);
                    totalScore += detail.score();
                }
            }

            leaderboard.add(new LeaderboardEntry(poll.name(), totalScore, details));
        }

        leaderboard.sort((a, b) -> Double.compare(b.totalScore(), a.totalScore()));
        return leaderboard;
    }

    private PredictionDetail evaluatePrediction(String eventId, String type, List<WcifPersonalBest> previousPbs, Map<String, WcifResult> compResults) {
        WcifResult actualResult = compResults.get(eventId);
        Integer achievedTime = null;

        if (actualResult != null) {
            achievedTime = "single".equalsIgnoreCase(type) ? actualResult.best() : actualResult.average();
        }

        if (achievedTime == null || achievedTime <= 0) {
            return new PredictionDetail(eventId, type, -1.0, "DNF/DNS/No compitió");
        }

        Optional<WcifPersonalBest> previousPb = previousPbs.stream()
                .filter(pb -> eventId.equalsIgnoreCase(pb.eventId()) && type.equalsIgnoreCase(pb.type()))
                .findFirst();

        if (previousPb.isEmpty() || previousPb.get().best() == null || previousPb.get().best() <= 0) {
            return new PredictionDetail(eventId, type, 1.5, "Nuevo evento / Primer PR");
        }

        Integer previousBest = previousPb.get().best();

        if (achievedTime <= previousBest) {
            return new PredictionDetail(eventId, type, 3.0, "PR batido o igualado");
        } else {
            return new PredictionDetail(eventId, type, -1.0, "No superó el PR previo");
        }
    }
}