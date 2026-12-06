package com.krs.flowtrack.flowtrack_api.controller;

import com.krs.flowtrack.flowtrack_api.dto.ApiResponse;
import com.krs.flowtrack.flowtrack_api.dto.WeeklyShiftRequest;
import com.krs.flowtrack.flowtrack_api.dto.WorkShiftRequest;
import com.krs.flowtrack.flowtrack_api.dto.WorkShiftResponse;
import com.krs.flowtrack.flowtrack_api.service.WorkShiftService;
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
@RequestMapping("/api/v1/work-shifts")
public class WorkShiftController {

    private final WorkShiftService workShiftService;

    public WorkShiftController(WorkShiftService workShiftService) {
        this.workShiftService = workShiftService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkShiftResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success("Work shifts retrieved", workShiftService.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkShiftResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Work shift retrieved", workShiftService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WorkShiftResponse>> create(@Valid @RequestBody WorkShiftRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Work shift created", workShiftService.create(request)));
    }

    @PostMapping("/weekly")
    public ResponseEntity<ApiResponse<List<WorkShiftResponse>>> createWeekly(
            @Valid @RequestBody WeeklyShiftRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Weekly work shifts created", workShiftService.createWeekly(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkShiftResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody WorkShiftRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Work shift updated", workShiftService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        workShiftService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Work shift deleted", null));
    }
}
