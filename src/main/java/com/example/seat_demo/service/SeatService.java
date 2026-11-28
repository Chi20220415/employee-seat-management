package com.example.seat_demo.service;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import com.example.seat_demo.repository.SeatRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeatService {

    private final SeatRepository seatRepository;

    public SeatService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    public List<Map<String, Object>> getSeatsByFloor(int floorNo) {
        return seatRepository.findByFloor(floorNo);
    }

    public List<Map<String, Object>> getAllSeats() {
        return seatRepository.findAllSeats();
    }

    public List<Map<String, Object>> getAllEmployees() {
        return seatRepository.findAllEmployees();
    }

    @Transactional
    public void updateEmployeeSeat(String empId, Integer newSeatSeq) {
        seatRepository.updateEmployeeSeat(empId, newSeatSeq);
    }
}