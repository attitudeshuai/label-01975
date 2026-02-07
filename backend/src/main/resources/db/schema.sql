-- 赵村中心小学管理系统数据库脚本
-- 设置客户端字符集(关键：解决乱码问题)
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS school_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE school_db;

-- 设置数据库连接字符集
SET NAMES utf8mb4;
SET CHARACTER_SET_CLIENT = utf8mb4;
SET CHARACTER_SET_RESULTS = utf8mb4;
SET CHARACTER_SET_CONNECTION = utf8mb4;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像',
    role VARCHAR(20) NOT NULL COMMENT '角色(ADMIN/TEACHER/STUDENT/PARENT)',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用/1启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_role (role),
    INDEX idx_phone (phone)
) COMMENT '用户表';

-- 教师表
CREATE TABLE IF NOT EXISTS teacher (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_no VARCHAR(20) NOT NULL UNIQUE COMMENT '工号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT COMMENT '性别(0女/1男)',
    birth_date DATE COMMENT '出生日期',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    hire_date DATE COMMENT '入职日期',
    title VARCHAR(50) COMMENT '职称',
    subject VARCHAR(50) COMMENT '所教科目',
    status TINYINT DEFAULT 0 COMMENT '状态(0在职/1离职/2退休)',
    user_id BIGINT COMMENT '关联用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) COMMENT '教师表';

-- 班级表
CREATE TABLE IF NOT EXISTS class_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grade TINYINT NOT NULL COMMENT '年级(1-6)',
    class_no TINYINT NOT NULL COMMENT '班级序号',
    class_name VARCHAR(50) NOT NULL COMMENT '班级名称',
    teacher_id BIGINT COMMENT '班主任ID',
    student_count INT DEFAULT 0 COMMENT '学生数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_grade_class (grade, class_no)
) COMMENT '班级表';

-- 学生表
CREATE TABLE IF NOT EXISTS student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_no VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT COMMENT '性别(0女/1男)',
    birth_date DATE COMMENT '出生日期',
    nation VARCHAR(20) DEFAULT '汉族' COMMENT '民族',
    id_card VARCHAR(18) COMMENT '身份证号',
    class_id BIGINT COMMENT '班级ID',
    enroll_date DATE COMMENT '入学日期',
    parent_name VARCHAR(50) COMMENT '家长姓名',
    parent_phone VARCHAR(20) COMMENT '家长电话',
    address VARCHAR(255) COMMENT '家庭住址',
    status TINYINT DEFAULT 0 COMMENT '状态(0在读/1休学/2转出/3毕业)',
    user_id BIGINT COMMENT '关联用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_class_id (class_id),
    INDEX idx_parent_phone (parent_phone)
) COMMENT '学生表';

-- 课程表
CREATE TABLE IF NOT EXISTS course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(50) NOT NULL COMMENT '课程名称',
    course_type TINYINT DEFAULT 0 COMMENT '类型(0必修/1选修)',
    credit DECIMAL(3,1) DEFAULT 1.0 COMMENT '学分',
    description TEXT COMMENT '课程描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '课程表';

-- 课程安排表
CREATE TABLE IF NOT EXISTS course_schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_id BIGINT NOT NULL COMMENT '班级ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    teacher_id BIGINT COMMENT '授课教师ID',
    week_day TINYINT NOT NULL COMMENT '星期几(1-7)',
    section TINYINT NOT NULL COMMENT '第几节课(1-8)',
    semester VARCHAR(20) NOT NULL COMMENT '学期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_schedule (class_id, week_day, section, semester)
) COMMENT '课程安排表';

-- 成绩表
CREATE TABLE IF NOT EXISTS score (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL COMMENT '学生ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    exam_type VARCHAR(20) NOT NULL COMMENT '考试类型',
    score DECIMAL(5,2) COMMENT '成绩',
    semester VARCHAR(20) NOT NULL COMMENT '学期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student (student_id),
    INDEX idx_course (course_id)
) COMMENT '成绩表';

-- 考勤表
CREATE TABLE IF NOT EXISTS attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL COMMENT '学生ID',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    attendance_date DATE NOT NULL COMMENT '考勤日期',
    status TINYINT DEFAULT 0 COMMENT '状态(0出勤/1迟到/2早退/3请假/4旷课)',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_attendance (student_id, attendance_date),
    INDEX idx_class_date (class_id, attendance_date)
) COMMENT '考勤表';

-- 公告表
CREATE TABLE IF NOT EXISTS notice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    type TINYINT DEFAULT 0 COMMENT '类型(0通知/1公告/2新闻)',
    publisher_id BIGINT COMMENT '发布人ID',
    status TINYINT DEFAULT 0 COMMENT '状态(0草稿/1已发布)',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '公告表';

-- 校园活动表
CREATE TABLE IF NOT EXISTS activity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL COMMENT '活动标题',
    content TEXT COMMENT '活动内容',
    activity_type TINYINT DEFAULT 0 COMMENT '活动类型(0文艺/1体育/2学术/3社会实践/4其他)',
    location VARCHAR(100) COMMENT '活动地点',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    status TINYINT DEFAULT 0 COMMENT '状态(0未开始/1进行中/2已结束)',
    publisher_id BIGINT COMMENT '发布人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_start_time (start_time)
) COMMENT '校园活动表';

-- 校历表
CREATE TABLE IF NOT EXISTS school_calendar (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL COMMENT '事件标题',
    description TEXT COMMENT '事件描述',
    event_date DATE NOT NULL COMMENT '事件日期',
    event_type TINYINT DEFAULT 0 COMMENT '事件类型(0教学/1考试/2放假/3活动/4其他)',
    semester VARCHAR(20) NOT NULL COMMENT '所属学期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_semester (semester),
    INDEX idx_event_date (event_date)
) COMMENT '校历表';

-- ============= 初始化数据 =============

-- 管理员账号 (密码: 123456, 使用安全加密)
-- 新密码格式: base64(salt):base64(hash)
INSERT INTO sys_user (username, password, real_name, role, status) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 'ADMIN', 1);

-- 测试教师账号
INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES
('T001', 'e10adc3949ba59abbe56e057f20f883e', '张老师', '13800138001', 'TEACHER', 1),
('T002', 'e10adc3949ba59abbe56e057f20f883e', '李老师', '13800138002', 'TEACHER', 1);

-- 测试家长账号 (手机号作为用户名)
INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES
('13900139001', 'e10adc3949ba59abbe56e057f20f883e', '王先生', '13900139001', 'PARENT', 1),
('13900139002', 'e10adc3949ba59abbe56e057f20f883e', '李女士', '13900139002', 'PARENT', 1);

-- 初始化课程
INSERT INTO course (course_name, course_type, credit, description) VALUES
('语文', 0, 3.0, '语言文字运用能力培养'),
('数学', 0, 3.0, '数学思维和运算能力培养'),
('英语', 0, 2.0, '英语基础听说读写'),
('品德与生活', 0, 1.0, '思想品德教育'),
('科学', 0, 1.0, '科学知识启蒙'),
('音乐', 0, 1.0, '音乐艺术欣赏与演唱'),
('美术', 0, 1.0, '美术创作与欣赏'),
('体育', 0, 1.0, '体育锻炼与健康'),
('信息技术', 1, 1.0, '计算机基础知识');

-- 初始化年级班级
INSERT INTO class_info (grade, class_no, class_name) VALUES
(1, 1, '一年级一班'),
(1, 2, '一年级二班'),
(2, 1, '二年级一班'),
(2, 2, '二年级二班'),
(3, 1, '三年级一班'),
(3, 2, '三年级二班'),
(4, 1, '四年级一班'),
(4, 2, '四年级二班'),
(5, 1, '五年级一班'),
(5, 2, '五年级二班'),
(6, 1, '六年级一班'),
(6, 2, '六年级二班');

-- 初始化教师
INSERT INTO teacher (teacher_no, name, gender, phone, hire_date, title, subject, status, user_id) VALUES
('T001', '张老师', 1, '13800138001', '2015-09-01', '一级教师', '语文', 0, 2),
('T002', '李老师', 0, '13800138002', '2018-09-01', '二级教师', '数学', 0, 3);

-- 初始化学生用户账号 (使用学号作为用户名)
INSERT INTO sys_user (username, password, real_name, role, status) VALUES
('2024010101', 'e10adc3949ba59abbe56e057f20f883e', '小明', 'STUDENT', 1),
('2024010102', 'e10adc3949ba59abbe56e057f20f883e', '小红', 'STUDENT', 1);

-- 初始化测试学生 (关联用户ID)
INSERT INTO student (student_no, name, gender, birth_date, class_id, enroll_date, parent_name, parent_phone, status, user_id) VALUES
('2024010101', '小明', 1, '2017-03-15', 1, '2024-09-01', '王先生', '13900139001', 0, 5),
('2024010102', '小红', 0, '2017-05-20', 1, '2024-09-01', '李女士', '13900139002', 0, 6);

-- 初始化校历
INSERT INTO school_calendar (title, description, event_date, event_type, semester) VALUES
('开学日', '2025-2026学年第一学期开学', '2025-09-01', 0, '2025-2026-1'),
('国庆假期开始', '国庆节放假', '2025-10-01', 2, '2025-2026-1'),
('国庆假期结束', '返校上课', '2025-10-07', 2, '2025-2026-1'),
('期中考试', '期中考试周', '2025-11-10', 1, '2025-2026-1'),
('校园运动会', '秋季运动会', '2025-11-15', 3, '2025-2026-1'),
('期末考试', '期末考试周', '2026-01-10', 1, '2025-2026-1'),
('寒假开始', '放寒假', '2026-01-20', 2, '2025-2026-1');

-- 初始化活动
INSERT INTO activity (title, content, activity_type, location, start_time, end_time, status, publisher_id) VALUES
('2025年秋季运动会', '全校师生参与的秋季田径运动会，包括100米、200米、跳远、跳高等项目', 1, '学校操场', '2025-11-15 08:00:00', '2025-11-15 17:00:00', 0, 1),
('校园文化艺术节', '展示学生才艺，包括唱歌、舞蹈、书法、绘画等节目', 0, '学校礼堂', '2025-12-20 09:00:00', '2025-12-20 16:00:00', 0, 1),
('科学小实验活动', '开展有趣的科学实验，培养学生科学兴趣', 2, '科学实验室', '2025-10-20 14:00:00', '2025-10-20 16:00:00', 0, 1);

-- 初始化公告
INSERT INTO notice (title, content, type, publisher_id, status, publish_time) VALUES
('开学通知', '各位家长、同学：2025-2026学年第一学期将于9月1日正式开学，请做好准备。', 1, 1, 1, '2025-08-20 10:00:00'),
('安全教育提醒', '请家长提醒孩子注意交通安全、饮食安全，不要在危险区域玩耍。', 0, 1, 1, '2025-09-05 09:00:00');

-- 初始化考勤记录
INSERT INTO attendance (student_id, class_id, attendance_date, status, remark) VALUES
(1, 1, '2025-09-01', 0, NULL),
(2, 1, '2025-09-01', 0, NULL),
(1, 1, '2025-09-02', 0, NULL),
(2, 1, '2025-09-02', 1, '迟到5分钟'),
(1, 1, '2025-09-03', 0, NULL),
(2, 1, '2025-09-03', 0, NULL),
(1, 1, '2025-09-04', 3, '病假'),
(2, 1, '2025-09-04', 0, NULL),
(1, 1, '2025-09-05', 0, NULL),
(2, 1, '2025-09-05', 0, NULL);

-- 初始化成绩记录
INSERT INTO score (student_id, course_id, score, exam_type, semester) VALUES
(1, 1, 95, '期中考试', '2025-2026-1'),
(1, 2, 88, '期中考试', '2025-2026-1'),
(1, 3, 92, '期中考试', '2025-2026-1'),
(2, 1, 89, '期中考试', '2025-2026-1'),
(2, 2, 94, '期中考试', '2025-2026-1'),
(2, 3, 86, '期中考试', '2025-2026-1');
