USE seat_demo;

-- ========================================
-- 1. 樓層座位表
-- ========================================

CREATE TABLE IF NOT EXISTS SeatingChart (
    FLOOR_SEAT_SEQ INT NOT NULL AUTO_INCREMENT,
    FLOOR_NO INT NOT NULL,
    SEAT_NO VARCHAR(20) NOT NULL,

    PRIMARY KEY (FLOOR_SEAT_SEQ),
    CONSTRAINT uq_floor_seat
        UNIQUE (FLOOR_NO, SEAT_NO)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- ========================================
-- 2. 員工資料表
-- ========================================

CREATE TABLE IF NOT EXISTS Employee (
    EMP_ID CHAR(5) NOT NULL,
    NAME VARCHAR(100) NOT NULL,
    EMAIL VARCHAR(255) NOT NULL,
    FLOOR_SEAT_SEQ INT NULL,

    PRIMARY KEY (EMP_ID),

    CONSTRAINT uq_employee_seat
        UNIQUE (FLOOR_SEAT_SEQ),

    CONSTRAINT chk_employee_id
        CHECK (CHAR_LENGTH(EMP_ID) = 5),

    CONSTRAINT fk_employee_seat
        FOREIGN KEY (FLOOR_SEAT_SEQ)
        REFERENCES SeatingChart(FLOOR_SEAT_SEQ)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
