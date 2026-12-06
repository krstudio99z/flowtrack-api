package com.krs.flowtrack.flowtrack_api.controller;

import com.krs.flowtrack.flowtrack_api.dto.ApiResponse;
import com.krs.flowtrack.flowtrack_api.dto.CashflowStatusResponse;
import com.krs.flowtrack.flowtrack_api.service.CashflowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cashflow")
public class CashflowController {

    private final CashflowService cashflowService;

    public CashflowController(CashflowService cashflowService) {
        this.cashflowService = cashflowService;
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<CashflowStatusResponse>> getStatus() {
        return ResponseEntity.ok(ApiResponse.success("Cashflow status retrieved", cashflowService.getCurrentStatus()));
    }
}
