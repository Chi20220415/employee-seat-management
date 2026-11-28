USE seat_demo;

DELIMITER $$

-- 查詢指定樓層的座位
DROP PROCEDURE IF EXISTS sp_get_seats$$

CREATE PROCEDURE sp_get_seats(
    IN p_floor_no INT
)
BEGIN
    SELECT
        s.FLOOR_SEAT_SEQ,
        s.FLOOR_NO,
        s.SEAT_NO,
        e.EMP_ID
    FROM seatingchart s
    LEFT JOIN employee e
        ON s.FLOOR_SEAT_SEQ = e.FLOOR_SEAT_SEQ
    WHERE (p_floor_no IS NULL OR s.FLOOR_NO = p_floor_no)
    ORDER BY s.FLOOR_NO, s.FLOOR_SEAT_SEQ;
END$$


-- 查詢員工清單
DROP PROCEDURE IF EXISTS sp_get_employees$$

CREATE PROCEDURE sp_get_employees()
BEGIN
    SELECT
        EMP_ID,
        NAME,
        EMAIL,
        FLOOR_SEAT_SEQ
    FROM employee
    ORDER BY EMP_ID;
END$$


-- 調整員工座位
DROP PROCEDURE IF EXISTS sp_update_employee_seat$$

CREATE PROCEDURE sp_update_employee_seat(
    IN p_emp_id CHAR(5),
    IN p_new_seat_seq INT
)
BEGIN
    DECLARE v_employee_count INT DEFAULT 0;
    DECLARE v_seat_count INT DEFAULT 0;
    DECLARE v_occupied_count INT DEFAULT 0;

    -- 1. 確認員工存在
    SELECT COUNT(*)
    INTO v_employee_count
    FROM employee
    WHERE EMP_ID = p_emp_id;

    IF v_employee_count = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Employee not found';
    END IF;

    -- 2. 如果不是清除座位，檢查目標座位
    IF p_new_seat_seq IS NOT NULL THEN

        -- 確認座位存在
        SELECT COUNT(*)
        INTO v_seat_count
        FROM seatingchart
        WHERE FLOOR_SEAT_SEQ = p_new_seat_seq;

        IF v_seat_count = 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Seat not found';
        END IF;

        -- 確認沒有被其他員工佔用
        SELECT COUNT(*)
        INTO v_occupied_count
        FROM employee
        WHERE FLOOR_SEAT_SEQ = p_new_seat_seq
          AND EMP_ID <> p_emp_id;

        IF v_occupied_count > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Seat already occupied';
        END IF;
    END IF;

    -- 3. 更新指定員工的座位
    UPDATE employee
    SET FLOOR_SEAT_SEQ = p_new_seat_seq
    WHERE EMP_ID = p_emp_id;

END$$


DELIMITER ;
