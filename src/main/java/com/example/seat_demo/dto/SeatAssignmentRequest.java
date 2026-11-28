package com.example.seat_demo.dto;

public class SeatAssignmentRequest {

    private Integer seatSeq;
    private boolean seatSeqProvided = false;

    public Integer getSeatSeq() {
        return seatSeq;
    }

    public void setSeatSeq(Integer seatSeq) {
        this.seatSeq = seatSeq;
        this.seatSeqProvided = true;
    }

    public boolean hasSeatSeq() {
        return seatSeqProvided;
    }
}