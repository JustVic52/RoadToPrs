package com.roadToPrs.main.model;

import com.roadToPrs.main.client.dto.WcifDtos.*;

import java.util.List;
import java.util.Map;

public class Models {

    // Predicción parseada desde el CSV
    public record PollEntry(
            String name,
            String hasWcaId,
            String wcaId,
            List<String> predictedSingles, // Todas las categorías marcadas
            List<String> predictedAverages // Todas las categorías marcadas
    ) {}

    // Entrada del Ranking final
    public record LeaderboardEntry(
            String name,
            double totalScore,
            List<PredictionDetail> details
    ) {}

    public record FullPerson(
            PollEntry pollEntry,
            WcifPerson wcifInfo,
            Map<String, WcifResult> results
    ) {}

    public record PredictionDetail(
            String eventId,
            String type,
            double score,
            String reason
    ) {}
}