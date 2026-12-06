package com.krs.flowtrack.flowtrack_api.controller;

import com.krs.flowtrack.flowtrack_api.dto.ApiResponse;
import com.krs.flowtrack.flowtrack_api.dto.DayOffSimulationRequest;
import com.krs.flowtrack.flowtrack_api.dto.DayOffSimulationResponse;
import com.krs.flowtrack.flowtrack_api.service.DayOffSimulatorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/simulator")
public class SimulatorController {

    private final DayOffSimulatorService dayOffSimulatorService;

    public SimulatorController(DayOffSimulatorService dayOffSimulatorService) {
        this.dayOffSimulatorService = dayOffSimulatorService;
    }

    @PostMapping("/day-off")
    public ResponseEntity<ApiResponse<DayOffSimulationResponse>> simulateDayOff(
            @Valid @RequestBody DayOffSimulationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Day-off impact calculated",
                dayOffSimulatorService.simulate(request)));
    }
}
