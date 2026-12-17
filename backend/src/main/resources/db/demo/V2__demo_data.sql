INSERT INTO DEPARTMENT_MST (DEPARTMENT_ID, DEPARTMENT_NAME) VALUES
    ('1', '開発部'),
    ('2', '営業部');

INSERT INTO TEAM_MST (TEAM_ID, TEAM_NAME, UNIT_NO) VALUES
    ('T0001', '開発1課', '1'),
    ('T0002', '開発2課', '1'),
    ('T0003', '営業1課', '2');

INSERT INTO EMPLOYEE_MST (
    EMP_ID, DEPARTMENT_ID, TEAM_ID, EMP_NO, ROLE,
    EMP_LNAME, EMP_FNAME, EMP_LNAME_KANA, EMP_FNAME_KANA,
    GENDER, BELONG, EMP_STATUS, MAIL_ADDRESS
) VALUES
    ('E0001', '1', 'T0001', '1001', '0', '山田', '太郎', 'ヤマダ', 'タロウ', '1', '1', '0', 'yamada@example.test'),
    ('E0002', '1', 'T0001', '1002', '1', '佐藤', '花子', 'サトウ', 'ハナコ', '2', '1', '0', 'sato@example.test'),
    ('E0003', '1', 'T0002', '1003', '0', '鈴木', '一郎', 'スズキ', 'イチロウ', '1', '1', '0', 'suzuki@example.test'),
    ('E0004', '2', 'T0003', '1004', '2', '田中', '美咲', 'タナカ', 'ミサキ', '2', '1', '0', 'tanaka@example.test'),
    ('E0005', '1', 'T0001', '1005', '3', '高橋', '健', 'タカハシ', 'ケン', '1', '1', '0', 'takahashi@example.test'),
    ('E0006', '1', 'T0001', '1006', '4', '小林', '誠', 'コバヤシ', 'マコト', '1', '1', '0', 'kobayashi@example.test');

INSERT INTO DEMO_ACCOUNT (USER_KEY, EMP_ID, ROLE_KEY) VALUES
    ('employee', 'E0001', 'EMPLOYEE'),
    ('leader', 'E0002', 'TEAM_LEAD'),
    ('manager', 'E0005', 'MANAGER'),
    ('head-office', 'E0004', 'HEAD_OFFICE'),
    ('president', 'E0006', 'PRESIDENT');

INSERT INTO ATTENDANCE_NOTICE (
    EMP_ID, LATE_DATE, SCHEDULED_TIME, ACTUAL_TIME, REASON_CATEGORY, REASON_DETAIL, ROUTE_NAME
) VALUES
    ('E0001', current_date - 1, '09:00', '09:20', '電車遅延', '車両点検による遅延', '山手線'),
    ('E0003', current_date - 2, '09:00', '09:15', '事故', '踏切安全確認', '中央線'),
    ('E0004', current_date - 3, '09:30', '09:45', '電車遅延', '混雑による遅延', '京浜東北線');
