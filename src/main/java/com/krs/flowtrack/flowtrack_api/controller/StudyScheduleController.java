package com.krs.flowtrack.flowtrack_api.controller;

import com.krs.flowtrack.flowtrack_api.dto.ApiResponse;
import com.krs.flowtrack.flowtrack_api.dto.StudyScheduleRequest;
import com.krs.flowtrack.flowtrack_api.dto.StudyScheduleResponse;
import com.krs.flowtrack.flowtrack_api.service.StudyScheduleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/study-schedules")
public class StudyScheduleController {

    private final StudyScheduleService studyScheduleService;

    public StudyScheduleController(StudyScheduleService studyScheduleService) {
        this.studyScheduleService = studyScheduleService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<StudyScheduleResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success("Study schedules retrieved", studyScheduleService.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudyScheduleResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Study schedule retrieved", studyScheduleService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StudyScheduleResponse>> create(
            @Valid @RequestBody StudyScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Study schedule created", studyScheduleService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StudyScheduleResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody StudyScheduleRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Study schedule updated", studyScheduleService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        studyScheduleService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Study schedule deleted", null));
    }
}
