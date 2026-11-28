package com.example.seat_demo.repository;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SeatRepository {

    private final JdbcTemplate jdbcTemplate;

    public SeatRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> findByFloor(int floorNo) {
        return jdbcTemplate.queryForList(
            "CALL sp_get_seats(?)",
            floorNo
        );
    }

    public List<Map<String, Object>> findAllSeats() {
        return jdbcTemplate.queryForList(
            "CALL sp_get_seats(NULL)"
        );
    }

    public List<Map<String, Object>> findAllEmployees() {
        return jdbcTemplate.queryForList(
            "CALL sp_get_employees()"
        );
    }

    public void updateEmployeeSeat(String empId, Integer newSeatSeq) {
        jdbcTemplate.update(
            "CALL sp_update_employee_seat(?, ?)",
            empId,
            newSeatSeq
        );
    }
}
