-- ============================================================
-- 宿舍管理系统 数据库建库脚本
-- 目标数据库：SQLite 3.8 及以上（Android API 24 起自带版本满足）
-- 数据库文件：dorm.db   版本号：1
-- 说明：本脚本由 onCreate 一次性执行；重复执行前请先删除旧库文件
-- ============================================================

PRAGMA foreign_keys = ON;

-- ------------------------------------------------------------
-- 1 楼栋表
-- ------------------------------------------------------------
CREATE TABLE t_building (
    building_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    building_name VARCHAR(20) NOT NULL UNIQUE,
    gender        INTEGER     NOT NULL CHECK (gender IN (0, 1)),
    floors        INTEGER     NOT NULL CHECK (floors BETWEEN 1 AND 30),
    status        INTEGER     NOT NULL DEFAULT 1 CHECK (status IN (0, 1)),
    manager_id    INTEGER     REFERENCES t_user (user_id) ON DELETE SET NULL
);

-- ------------------------------------------------------------
-- 2 房间表
-- ------------------------------------------------------------
CREATE TABLE t_room (
    room_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    building_id INTEGER     NOT NULL REFERENCES t_building (building_id) ON DELETE RESTRICT,
    room_no     VARCHAR(10) NOT NULL,
    capacity    INTEGER     NOT NULL CHECK (capacity BETWEEN 1 AND 12),
    occupied    INTEGER     NOT NULL DEFAULT 0 CHECK (occupied >= 0),
    status      INTEGER     NOT NULL DEFAULT 1 CHECK (status IN (0, 1)),
    CHECK (occupied <= capacity)
);

-- ------------------------------------------------------------
-- 3 用户表（学生、宿管员、管理员共用）
-- ------------------------------------------------------------
CREATE TABLE t_user (
    user_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    account     VARCHAR(20) NOT NULL CHECK (length(account) BETWEEN 4 AND 20),
    password    VARCHAR(64) NOT NULL,
    name        VARCHAR(20) NOT NULL,
    role        INTEGER     NOT NULL DEFAULT 0 CHECK (role IN (0, 1, 2)),
    gender      INTEGER     CHECK (gender IN (0, 1)),
    phone       VARCHAR(15),
    building_id INTEGER     REFERENCES t_building (building_id) ON DELETE SET NULL,
    room_id     INTEGER     REFERENCES t_room (room_id) ON DELETE SET NULL,
    status      INTEGER     NOT NULL DEFAULT 1 CHECK (status IN (0, 1)),
    -- 学生不辖楼栋；宿管员与管理员不占床位；学生必须登记性别（房间性别继承楼栋）
    CHECK (role <> 0 OR building_id IS NULL),
    CHECK (role <> 0 OR gender IS NOT NULL),
    CHECK (role = 0 OR room_id IS NULL)
);

-- ------------------------------------------------------------
-- 4 住宿记录表
-- ------------------------------------------------------------
CREATE TABLE t_checkin (
    checkin_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id    INTEGER NOT NULL REFERENCES t_user (user_id) ON DELETE RESTRICT,
    room_id       INTEGER NOT NULL REFERENCES t_room (room_id) ON DELETE RESTRICT,
    bed_no        INTEGER NOT NULL CHECK (bed_no > 0),
    checkin_date  TEXT    NOT NULL CHECK (checkin_date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'),
    checkout_date TEXT    CHECK (checkout_date IS NULL
                                 OR checkout_date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'),
    status        INTEGER NOT NULL DEFAULT 1 CHECK (status IN (0, 1)),
    -- 在住不得有退宿日期，已退必须有退宿日期且不早于入住日期
    CHECK (status <> 1 OR checkout_date IS NULL),
    CHECK (status <> 0 OR checkout_date IS NOT NULL),
    CHECK (checkout_date IS NULL OR checkout_date >= checkin_date)
);

-- ------------------------------------------------------------
-- 5 调宿申请表
-- ------------------------------------------------------------
CREATE TABLE t_transfer (
    transfer_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id     INTEGER NOT NULL REFERENCES t_user (user_id) ON DELETE RESTRICT,
    from_room_id   INTEGER NOT NULL REFERENCES t_room (room_id) ON DELETE RESTRICT,
    to_room_id     INTEGER NOT NULL REFERENCES t_room (room_id) ON DELETE RESTRICT,
    reason         TEXT    NOT NULL CHECK (length(reason) BETWEEN 5 AND 200),
    apply_time     TEXT    NOT NULL CHECK (apply_time GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9] [0-9][0-9]:[0-9][0-9]:[0-9][0-9]'),
    status         INTEGER NOT NULL DEFAULT 0 CHECK (status IN (0, 1, 2)),
    approver_id    INTEGER REFERENCES t_user (user_id) ON DELETE SET NULL,
    approve_time   TEXT,
    approve_remark TEXT    CHECK (approve_remark IS NULL OR length(approve_remark) <= 200),
    CHECK (from_room_id <> to_room_id),
    -- 驳回必须留原因，未审批不得填审批时间
    CHECK (status <> 2 OR (approve_remark IS NOT NULL AND length(approve_remark) > 0)),
    CHECK (status = 0 OR approve_time IS NOT NULL)
);

-- ------------------------------------------------------------
-- 6 报修单表
-- ------------------------------------------------------------
CREATE TABLE t_repair (
    repair_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id  INTEGER NOT NULL REFERENCES t_user (user_id) ON DELETE RESTRICT,
    room_id     INTEGER NOT NULL REFERENCES t_room (room_id) ON DELETE RESTRICT,
    item        TEXT    NOT NULL CHECK (length(item) BETWEEN 1 AND 20),
    description TEXT    NOT NULL CHECK (length(description) BETWEEN 10 AND 200),
    photo_path  TEXT,
    report_time TEXT    NOT NULL CHECK (report_time GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9] [0-9][0-9]:[0-9][0-9]:[0-9][0-9]'),
    status      INTEGER NOT NULL DEFAULT 0 CHECK (status IN (0, 1, 2, 3)),
    handler_id  INTEGER REFERENCES t_user (user_id) ON DELETE SET NULL,
    finish_time TEXT,
    remark      TEXT    CHECK (remark IS NULL OR length(remark) <= 200),
    -- 已完成必须有完成时间；已驳回必须有处理意见
    CHECK (status <> 2 OR finish_time IS NOT NULL),
    CHECK (status <> 3 OR (remark IS NOT NULL AND length(remark) > 0))
);

-- ------------------------------------------------------------
-- 7 水电账单表
-- ------------------------------------------------------------
CREATE TABLE t_bill (
    bill_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id     INTEGER NOT NULL REFERENCES t_room (room_id) ON DELETE RESTRICT,
    month       TEXT    NOT NULL CHECK (month GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]'),
    water_last  REAL    NOT NULL DEFAULT 0 CHECK (water_last >= 0),
    water_curr  REAL    NOT NULL CHECK (water_curr >= 0),
    elec_last   REAL    NOT NULL DEFAULT 0 CHECK (elec_last >= 0),
    elec_curr   REAL    NOT NULL CHECK (elec_curr >= 0),
    water_fee   REAL    NOT NULL DEFAULT 0 CHECK (water_fee >= 0),
    elec_fee    REAL    NOT NULL DEFAULT 0 CHECK (elec_fee >= 0),
    total_fee   REAL    NOT NULL DEFAULT 0 CHECK (total_fee >= 0),
    pay_status  INTEGER NOT NULL DEFAULT 0 CHECK (pay_status IN (0, 1)),
    pay_time    TEXT,
    CHECK (water_curr >= water_last),
    CHECK (elec_curr >= elec_last),
    -- 合计应等于分项之和（容许壹分钱以内的浮点误差）
    CHECK (abs(total_fee - (water_fee + elec_fee)) < 0.01),
    CHECK (pay_status <> 1 OR pay_time IS NOT NULL)
);

-- ------------------------------------------------------------
-- 8 公告表
-- ------------------------------------------------------------
CREATE TABLE t_notice (
    notice_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    title        VARCHAR(60) NOT NULL,
    content      TEXT        NOT NULL,
    publisher_id INTEGER     NOT NULL REFERENCES t_user (user_id) ON DELETE RESTRICT,
    publish_time TEXT        NOT NULL CHECK (publish_time GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9] [0-9][0-9]:[0-9][0-9]:[0-9][0-9]'),
    scope        INTEGER     NOT NULL DEFAULT 0 CHECK (scope IN (0, 1)),
    building_id  INTEGER     REFERENCES t_building (building_id) ON DELETE CASCADE,
    -- 指定楼栋公告必须带楼栋；全部可见公告不得带楼栋
    CHECK (scope <> 1 OR building_id IS NOT NULL),
    CHECK (scope <> 0 OR building_id IS NULL)
);

-- ------------------------------------------------------------
-- 9 查寝记录表
-- ------------------------------------------------------------
CREATE TABLE t_inspection (
    inspect_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id      INTEGER NOT NULL REFERENCES t_room (room_id) ON DELETE RESTRICT,
    student_id   INTEGER NOT NULL REFERENCES t_user (user_id) ON DELETE RESTRICT,
    inspect_date TEXT    NOT NULL CHECK (inspect_date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'),
    status       INTEGER NOT NULL CHECK (status IN (0, 1, 2, 3)),
    recorder_id  INTEGER NOT NULL REFERENCES t_user (user_id) ON DELETE RESTRICT,
    remark       TEXT    CHECK (remark IS NULL OR length(remark) <= 100)
);

-- ============================================================
-- 索引
-- ============================================================
CREATE UNIQUE INDEX idx_user_account      ON t_user (account);
CREATE        INDEX idx_user_room         ON t_user (room_id);
CREATE UNIQUE INDEX idx_room_building_no  ON t_room (building_id, room_no);
CREATE        INDEX idx_checkin_room      ON t_checkin (room_id, status);
CREATE        INDEX idx_checkin_student   ON t_checkin (student_id, status);
CREATE UNIQUE INDEX uq_checkin_room_bed_active ON t_checkin (room_id, bed_no) WHERE status = 1;
CREATE UNIQUE INDEX uq_checkin_student_active  ON t_checkin (student_id)     WHERE status = 1;
CREATE UNIQUE INDEX uq_transfer_pending   ON t_transfer (student_id)  WHERE status = 0;
CREATE        INDEX idx_transfer_status   ON t_transfer (status, apply_time);
CREATE        INDEX idx_repair_room_item  ON t_repair (room_id, item);
CREATE UNIQUE INDEX uq_repair_active      ON t_repair (room_id, item) WHERE status IN (0, 1);
CREATE        INDEX idx_repair_status     ON t_repair (status, report_time);
CREATE UNIQUE INDEX uq_bill_room_month    ON t_bill (room_id, month);
CREATE        INDEX idx_bill_pay          ON t_bill (pay_status);
CREATE UNIQUE INDEX uq_inspect_stu_date   ON t_inspection (student_id, inspect_date);
CREATE        INDEX idx_notice_building   ON t_notice (scope, building_id);

-- ============================================================
-- 视图
-- ============================================================
CREATE VIEW v_room_status AS
SELECT b.building_id,
       b.building_name,
       b.gender,
       r.room_id,
       r.room_no,
       r.capacity,
       r.occupied,
       b.status AS building_status,
       r.status AS room_status,
       r.capacity - r.occupied AS free_beds
FROM t_room r
JOIN t_building b ON b.building_id = r.building_id;

CREATE VIEW v_checkin_detail AS
SELECT c.checkin_id,
       u.user_id,
       u.account AS student_no,
       u.name    AS student_name,
       b.building_name,
       r.room_no,
       c.bed_no,
       c.checkin_date
FROM t_checkin c
JOIN t_user u   ON u.user_id = c.student_id
JOIN t_room r   ON r.room_id = c.room_id
JOIN t_building b ON b.building_id = r.building_id
WHERE c.status = 1;

CREATE VIEW v_repair_detail AS
SELECT rp.repair_id,
       rp.status,
       rp.item,
       rp.description,
       rp.photo_path,
       rp.report_time,
       rp.finish_time,
       rp.remark,
       u.account  AS student_no,
       u.name     AS student_name,
       rm.room_no,
       b.building_name,
       h.name     AS handler_name
FROM t_repair rp
JOIN t_user u      ON u.user_id = rp.student_id
JOIN t_room rm     ON rm.room_id = rp.room_id
JOIN t_building b  ON b.building_id = rm.building_id
LEFT JOIN t_user h ON h.user_id = rp.handler_id;

CREATE VIEW v_bill_detail AS
SELECT bl.bill_id,
       b.building_name,
       r.room_no,
       bl.month,
       bl.water_curr - bl.water_last AS water_usage,
       bl.elec_curr - bl.elec_last   AS elec_usage,
       bl.total_fee,
       bl.pay_status,
       bl.pay_time
FROM t_bill bl
JOIN t_room r      ON r.room_id = bl.room_id
JOIN t_building b  ON b.building_id = r.building_id;

CREATE VIEW v_pending_transfer AS
SELECT t.transfer_id,
       u.account AS student_no,
       u.name    AS student_name,
       rf.room_no AS from_room_no,
       rt.room_no AS to_room_no,
       t.reason,
       t.apply_time
FROM t_transfer t
JOIN t_user u ON u.user_id = t.student_id
JOIN t_room rf ON rf.room_id = t.from_room_id
JOIN t_room rt ON rt.room_id = t.to_room_id
WHERE t.status = 0;

-- ============================================================
-- 初始数据
-- 说明：口令统一为 123456 的 MD5 摘要，仅供课程演示，正式使用须改为加盐摘要
-- ============================================================

-- 1 楼栋：先插入，负责人暂空（与用户表循环引用，后回填）
INSERT INTO t_building (building_name, gender, floors) VALUES ('一号楼', 0, 6);
INSERT INTO t_building (building_name, gender, floors) VALUES ('二号楼', 1, 6);
INSERT INTO t_building (building_name, gender, floors) VALUES ('三号楼', 1, 6);

-- 2 房间：三栋 × 六层 × 十间 = 180 间，每间 4 床，共 720 床
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 60
)
INSERT INTO t_room (building_id, room_no, capacity, occupied)
SELECT b.building_id,
       printf('%d%02d', 1 + (n - 1) / 10, n - ((n - 1) / 10) * 10),
       4,
       0
FROM seq CROSS JOIN t_building b
ORDER BY b.building_id, n;

-- 3 用户：1 名管理员 + 3 名宿管员 + 61 名学生 = 65 人
INSERT INTO t_user (account, password, name, role, gender, phone, building_id, status) VALUES
 ('admin',   'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 2, 0, '13800000000', NULL, 1),
 ('manager1','e10adc3949ba59abbe56e057f20f883e', '宿管员甲',   1, 0, '13800000001', 1, 1),
 ('manager2','e10adc3949ba59abbe56e057f20f883e', '宿管员乙',   1, 1, '13800000002', 2, 1),
 ('manager3','e10adc3949ba59abbe56e057f20f883e', '宿管员丙',   1, 1, '13800000003', 3, 1);

WITH RECURSIVE stu(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM stu WHERE n < 61
)
INSERT INTO t_user (account, password, name, role, gender, status)
SELECT printf('2023%04d', n),
       'e10adc3949ba59abbe56e057f20f883e',
       '学生' || printf('%02d', n),
       0,
       CASE WHEN n <= 31 THEN 0 ELSE 1 END,
       1
FROM stu;

-- 4 回填楼栋负责人
UPDATE t_building SET manager_id = (SELECT user_id FROM t_user WHERE account = 'manager1') WHERE building_id = 1;
UPDATE t_building SET manager_id = (SELECT user_id FROM t_user WHERE account = 'manager2') WHERE building_id = 2;
UPDATE t_building SET manager_id = (SELECT user_id FROM t_user WHERE account = 'manager3') WHERE building_id = 3;

-- 5 住宿记录：24 名已分配学生，每间房一人，床位号 1
--   前 12 名男生住一号楼，后 12 名女生住二号楼，各占 12 间房的 1 号床
WITH stu AS (
    SELECT user_id,
           gender,
           CASE WHEN CAST(substr(account, 5, 4) AS INTEGER) <= 31
                THEN CAST(substr(account, 5, 4) AS INTEGER)
                ELSE CAST(substr(account, 5, 4) AS INTEGER) - 31
           END AS idx
    FROM t_user
    WHERE CAST(substr(account, 5, 4) AS INTEGER) BETWEEN 1 AND 12
       OR CAST(substr(account, 5, 4) AS INTEGER) BETWEEN 32 AND 43
),
rms AS (
    SELECT r1.room_id,
           r1.building_id,
           (SELECT COUNT(*) FROM t_room r2
             WHERE r2.building_id = r1.building_id AND r2.room_id <= r1.room_id) AS rn
    FROM t_room r1
)
INSERT INTO t_checkin (student_id, room_id, bed_no, checkin_date, status)
SELECT s.user_id,
       r.room_id,
       1,
       '2026-09-01',
       1
FROM stu s
JOIN rms r ON r.building_id = CASE WHEN s.gender = 0 THEN 1 ELSE 2 END
          AND r.rn = s.idx;
-- 6 同步冗余字段：房间占用数与学生房间
UPDATE t_room
   SET occupied = (SELECT COUNT(*) FROM t_checkin c WHERE c.room_id = t_room.room_id AND c.status = 1);

UPDATE t_user
   SET room_id = (SELECT room_id FROM t_checkin c WHERE c.student_id = t_user.user_id AND c.status = 1)
 WHERE role = 0;

-- 7 一条示例公告（全部可见）
INSERT INTO t_notice (title, content, publisher_id, publish_time, scope, building_id)
SELECT '开学住宿安排通知',
       '请各位同学于九月一日前完成入住登记，逾期未到者床位不予保留。',
       user_id,
       '2026-08-25 09:00:00',
       0,
       NULL
FROM t_user WHERE account = 'admin';
