package com.flashlearn.controller;

import com.flashlearn.dto.FavoriteWordDTO;
import com.flashlearn.dto.ReviewRequest;
import com.flashlearn.dto.StudySessionRequest;
import com.flashlearn.dto.UserStatsDTO;
import com.flashlearn.dto.DailyGoalRequest;
import com.flashlearn.entity.Language;
import com.flashlearn.entity.ReviewDifficulty;
import com.flashlearn.service.MarkedWordService;
import com.flashlearn.service.StudyService;
import com.flashlearn.service.StudyStatsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class StudyController {

    private final StudyStatsService studyStatsService;
    private final StudyService studyService;
    private final MarkedWordService markedWordService;

    public StudyController(StudyStatsService studyStatsService,
                           StudyService studyService,
                           MarkedWordService markedWordService) {
        this.studyStatsService = studyStatsService;
        this.studyService = studyService;
        this.markedWordService = markedWordService;
    }

    @PostMapping("/study/session")
    public UserStatsDTO recordSession(@Valid @RequestBody StudySessionRequest request) {
        return studyStatsService.recordSession(request);
    }

    @PostMapping("/study/review")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recordReview(@Valid @RequestBody ReviewRequest request) {
        studyService.recordReview(request);
    }

    @GetMapping("/users/me/stats")
    public UserStatsDTO getStats() {
        return studyStatsService.getStats();
    }

    @PutMapping("/users/me/goal")
    public UserStatsDTO updateGoal(@Valid @RequestBody DailyGoalRequest request) {
        return studyStatsService.updateDailyGoal(request.getDailyGoal());
    }

    @GetMapping("/study/marked")
    public List<FavoriteWordDTO> getMarkedWords(
            @RequestParam ReviewDifficulty difficulty,
            @RequestParam Language language) {
        return markedWordService.getMarkedWords(difficulty, language);
    }
}
