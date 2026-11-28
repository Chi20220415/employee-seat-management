USE seat_demo;

INSERT INTO seatingchart (FLOOR_NO, SEAT_NO)
VALUES
    (1, '座位1'),
    (1, '座位2'),
    (1, '座位3'),
    (1, '座位4'),
    (2, '座位1'),
    (2, '座位2'),
    (2, '座位3'),
    (2, '座位4'),
    (3, '座位1'),
    (3, '座位2'),
    (3, '座位3'),
    (3, '座位4'),
    (4, '座位1'),
    (4, '座位2'),
    (4, '座位3'),
    (4, '座位4');

INSERT INTO employee
    (EMP_ID, NAME, EMAIL, FLOOR_SEAT_SEQ)
VALUES
    ('00001', '測試員工甲', 'test01@example.com',
        (SELECT FLOOR_SEAT_SEQ
         FROM seatingchart
         WHERE FLOOR_NO = 1 AND SEAT_NO = '座位1')),

    ('00002', '測試員工乙', 'test02@example.com',
        (SELECT FLOOR_SEAT_SEQ
         FROM seatingchart
         WHERE FLOOR_NO = 2 AND SEAT_NO = '座位2')),

    ('00003', '測試員工丙', 'test03@example.com', NULL);
