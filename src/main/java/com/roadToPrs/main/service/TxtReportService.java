package com.roadToPrs.main.service;

import com.roadToPrs.main.model.Models.LeaderboardEntry;
import com.roadToPrs.main.model.Models.PredictionDetail;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

@Service
public class TxtReportService {

    public String exportToTxt(List<LeaderboardEntry> leaderboard, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("=====================================================");
            writer.newLine();
            writer.write("              RANKING DE PREDICCIONES                ");
            writer.newLine();
            writer.write("=====================================================");
            writer.newLine();
            writer.newLine();

            for (LeaderboardEntry entry : leaderboard) {
                writer.write(String.format("Competidor: %s | Puntos Totales: %.2f", entry.name(), entry.totalScore()));
                writer.newLine();
                writer.write("Desglose de predicciones:");
                writer.newLine();

                if (entry.details() == null || entry.details().isEmpty()) {
                    writer.write("  - Sin predicciones registradas.");
                    writer.newLine();
                } else {
                    for (PredictionDetail detail : entry.details()) {
                        String sign = detail.score() >= 0 ? "+" : "";
                        writer.write(String.format("  - [%s - %s] -> %s%.2f pts (%s)",
                                detail.eventId(),
                                detail.type().toUpperCase(),
                                sign,
                                detail.score(),
                                detail.reason()));
                        writer.newLine();
                    }
                }

                writer.write("-----------------------------------------------------");
                writer.newLine();
            }

            return filePath;
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo TXT", e);
        }
    }
}