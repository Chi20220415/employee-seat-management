package com.example.seat_demo.controller;

import java.util.List;
import java.util.Map;
import com.example.seat_demo.service.SeatService;
import com.example.seat_demo.dto.SeatAssignmentRequest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @GetMapping("/api/seats")
    public List<Map<String, Object>> getSeats(
            @RequestParam("floor") int floorNo) {

        return seatService.getSeatsByFloor(floorNo);
    }

    @GetMapping("/api/seats/all")
    public List<Map<String, Object>> getAllSeats() {
        return seatService.getAllSeats();
    }

    @GetMapping("/api/employees")
    public List<Map<String, Object>> getAllEmployees() {
        return seatService.getAllEmployees();
    }


    @PutMapping("/api/employees/{empId}/seat")
    public ResponseEntity<Void> updateEmployeeSeat(
            @PathVariable String empId,
            @RequestBody SeatAssignmentRequest request) {

        // 員工編號必須是五個字元
        if (empId.length() != 5) {
            return ResponseEntity.badRequest().build();
        }

        seatService.updateEmployeeSeat(
            empId,
            request.seatSeq()
        );

        return ResponseEntity.noContent().build();
    }
}
