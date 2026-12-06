package com.krs.flowtrack.flowtrack_api.controller;

import com.krs.flowtrack.flowtrack_api.dto.ApiResponse;
import com.krs.flowtrack.flowtrack_api.dto.SavingsGoalRequest;
import com.krs.flowtrack.flowtrack_api.dto.SavingsGoalResponse;
import com.krs.flowtrack.flowtrack_api.service.SavingsGoalService;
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
@RequestMapping("/api/v1/savings-goals")
public class SavingsGoalController {

    private final SavingsGoalService savingsGoalService;

    public SavingsGoalController(SavingsGoalService savingsGoalService) {
        this.savingsGoalService = savingsGoalService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SavingsGoalResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.success("Savings goals retrieved", savingsGoalService.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SavingsGoalResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Savings goal retrieved", savingsGoalService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SavingsGoalResponse>> create(
            @Valid @RequestBody SavingsGoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Savings goal created", savingsGoalService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SavingsGoalResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody SavingsGoalRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Savings goal updated", savingsGoalService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        savingsGoalService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Savings goal deleted", null));
    }
}
