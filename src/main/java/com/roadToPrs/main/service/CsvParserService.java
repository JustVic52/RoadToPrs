package com.roadToPrs.main.service;
import com.opencsv.CSVReader;
import com.roadToPrs.main.model.Models.PollEntry;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CsvParserService {

    public List<PollEntry> parseCsv(MultipartFile file) {
        List<PollEntry> predictions = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            String[] line;
            reader.readNext(); // Saltar cabecera: wcaId,name,eventId,predictedSingle,predictedAverage
            while ((line = reader.readNext()) != null) {
                predictions.add(new PollEntry(
                        line[1].trim(),
                        line[2].trim(),
                        line[3].trim(),
                        parseCat(line[4].trim()),
                        parseCat(line[5].trim())
                ));
            }
        } catch (Exception e) {
            throw new RuntimeException("Error al procesar el archivo CSV", e);
        }
        return predictions;
    }

    private List<String> parseCat(String categories) {
        if (categories == null || categories.isBlank()) return null;

        return Arrays.stream(categories.split(";"))
                .map(s -> switch (s) {
                    case "2x2x2" -> "222";
                    case "3x3x3" -> "333";
                    case "4x4x4" -> "444";
                    case "5x5x5" -> "555";
                    case "6x6x6" -> "666";
                    case "7x7x7" -> "777";
                    case "3x3x3 a una mano | 3x3x3 one handed" -> "333oh";
                    case "3x3x3 a ciegas | 3x3x3 blindfolded" -> "333bf";
                    case "3x3x3 menos movimientos | 3x3x3 fewest moves" -> "333fm";
                    case "4x4x4 a ciegas | 4x4x4 blindfolded" -> "444bf";
                    case "5x5x5 a ciegas | 5x5x5 blindfolded" -> "555bf";
                    case "3x3x3 multi ciega | 3x3x3 multi blind" -> "333mbf";
                    case "FTO" -> "fto";
                    case "Skewb" -> "skewb";
                    case "Pyraminx" -> "pyram";
                    case "Clock" -> "clock";
                    case "Square-1" -> "sq1";
                    case "Megaminx" -> "minx";
                    default -> s;
                }).toList();
    }
}