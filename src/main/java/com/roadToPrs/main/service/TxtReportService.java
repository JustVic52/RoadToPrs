package com.roadToPrs.main.service;

import com.roadToPrs.main.model.Models.LeaderboardEntry;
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
                String line = String.format("Nombre: %s | Puntos: %.2f",
                        entry.name(),
                        entry.totalScore());
                writer.write(line);
                writer.newLine();
            }

            writer.write("=====================================================");
            writer.newLine();
            return filePath;
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo TXT", e);
        }
    }
}