package com.roadToPrs.main.controller;
import com.roadToPrs.main.client.WcaApiClient;
import com.roadToPrs.main.client.dto.WcifDtos.*;
import com.roadToPrs.main.model.Models.*;
import com.roadToPrs.main.service.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/predictor")
public class PredictorController {

    private final CsvParserService csvParserService;
    private final WcaApiClient wcaApiClient;
    private final WcaSyncService wcaSyncService;
    private final ScoringService scoringService;
    private final TxtReportService txtReportService;

    public PredictorController(CsvParserService csvParserService,
                               WcaApiClient wcaApiClient,
                               WcaSyncService wcaSyncService,
                               ScoringService scoringService,
                               TxtReportService txtReportService) {
        this.csvParserService = csvParserService;
        this.wcaApiClient = wcaApiClient;
        this.wcaSyncService = wcaSyncService;
        this.scoringService = scoringService;
        this.txtReportService = txtReportService;
    }

    @PostMapping("/process")
    public ResponseEntity<List<LeaderboardEntry>> processPredictions(
            @RequestParam("competitionId") String competitionId,
            @RequestParam("file") MultipartFile file) {

        List<PollEntry> predictions = csvParserService.parseCsv(file);
        String token = wcaApiClient.fetchAccessToken();
        WcifCompetition wcif = wcaApiClient.getCompetitionWcif(competitionId, token);
        List<FullPerson> actualResults = wcaSyncService.extractResultsForCompetitors(wcif, predictions);
        List<LeaderboardEntry> leaderboard = scoringService.calculateRanking(actualResults);

        // Guardar archivo en disco
        txtReportService.exportToTxt(leaderboard, "ranking_" + competitionId + ".txt");

        return ResponseEntity.ok(leaderboard);
    }

    // Devuelve el archivo TXT para descargar directamente en la petición HTTP
    @PostMapping("/process/download-txt")
    public ResponseEntity<byte[]> downloadTxtReport(
            @RequestParam("competitionId") String competitionId,
            @RequestParam("file") MultipartFile file) throws Exception {

        List<PollEntry> predictions = csvParserService.parseCsv(file);
        String token = wcaApiClient.fetchAccessToken();
        WcifCompetition wcif = wcaApiClient.getCompetitionWcif(competitionId, token);
        List<FullPerson> actualResults = wcaSyncService.extractResultsForCompetitors(wcif, predictions);
        List<LeaderboardEntry> leaderboard = scoringService.calculateRanking(actualResults);

        String filePath = txtReportService.exportToTxt(leaderboard, "ranking_" + competitionId + ".txt");
        File txtFile = new File(filePath);
        byte[] fileBytes = Files.readAllBytes(txtFile.toPath());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ranking_" + competitionId + ".txt\"")
                .contentType(MediaType.TEXT_PLAIN)
                .body(fileBytes);
    }
}