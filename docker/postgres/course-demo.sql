\set ON_ERROR_STOP on
-- Local coursework demonstration only. Includes local demo accounts and original questions.
BEGIN;

CREATE TEMP TABLE demo_question (
    seq integer PRIMARY KEY, subject_no integer NOT NULL, stem text NOT NULL,
    option_a text NOT NULL, option_b text NOT NULL, option_c text NOT NULL, option_d text NOT NULL,
    correct_option text NOT NULL, analysis text NOT NULL
) ON COMMIT DROP;

INSERT INTO demo_question VALUES
    (1, 1, '浏览器重复向服务端发送同一个订单请求。哪种做法能防止订单被创建两次？', '为每次请求创建不同的订单号', '使用幂等键并在服务端建立唯一约束', '只在按钮上增加动画', '增加响应报文大小', 'B', '客户端重试可能绕过按钮限制，服务端按幂等键返回已有结果。'),
    (2, 1, '页面在固定间隔查询后台任务。哪个 HTTP 方法适用于只读取当前进度？', 'GET', 'POST', 'PATCH', 'DELETE', 'A', '查询进度不修改资源，GET 符合读取语义。'),
    (3, 1, '需要让数据库保证若干条写入同时完成。应把它们放在什么边界内？', '同一个浏览器标签', '同一份 CSS 文件', '同一个事务', '同一个 HTTP 请求头', 'C', '事务在提交前保证原子性，失败时一起回滚。'),
    (4, 1, '一个 GET 请求返回 404。这个状态码通常表达什么？', '已创建资源', '服务器已接受异步任务', '客户端必须跳转', '服务器结点未找到对应资源', 'D', '404 表示目标资源未找到，和请求成功的 200 不同。'),
    (5, 2, '在线交卷后报表计算较慢。要缩短交卷接口的响应时间，哪种方案更合适？', '在请求线程里等待所有报告生成', '先保存答卷和计算任务，再由后台处理', '让浏览器直接写数据库', '每次交卷都重启后端', 'B', '交卷事务保存答卷和作业，后台工作线程再生成报告。'),
    (6, 2, '教师点开另一个账号的报告链接。服务端还应检查什么？', '确认当前账号有权访问该报告', '检查浏览器的窗口宽度', '依据链接来源直接放行', '让页面自行决定是否显示', 'A', '服务端要按用户身份和资源归属检查访问权限。'),
    (7, 2, '页面 A 与页面 B 同时编辑同一记录，系统需要识别后一条更新基于过期版本。可用哪种办法？', '按浏览器语言顺序接受请求', '给两个页面设置相同标题', '在更新条件中核对记录版本并检查影响行数', '把所有请求的版本固定为 1', 'C', '乐观锁通过对比更新前的版本判断是否存在并发冲突。'),
    (8, 3, '在架构论文中论证选择前后端分离，哪项信息最有说服力？', '只列出框架名称', '只描述界面颜色', '声称它适合所有项目', '结合团队分工和接口成本举例说明取舍', 'D', '写清上下文、实际收益与额外成本，才能支持选型结论。'),
    (9, 3, '论述接口性能改进，应怎样比较优化前后的结果？', '分别用不同数据库和不同负载', '采用相同数据及负载，并说明测量口径', '只对比两张页面截图', '只引用框架官方宣传', 'B', '一致的数据、负载和指标使前后对比更具可解释性。'),
    (10, 3, '论文需要说明异步判分的可靠性。哪项证据最直接？', '展示提交成功后的背景图', '列出前端依赖体积', '记录失败重试时的任务状态和最终结果', '只展示无异常时的接口文档', 'C', '状态变化与最终结果能检验失败是否被记录以及重试是否有效。');

INSERT INTO cm_exam_certification
    (id, certification_code, certification_name, qualification_level, status, sort_order)
VALUES (980000000000001000, 'WEB_COURSE_DEMO', 'Web 应用开发课程演示', 'HIGH', '0', 90);

INSERT INTO cm_exam_subject (id, certification_id, subject_code, subject_name) VALUES
    (980000000000001011, 980000000000001000, 'COMPREHENSIVE', '综合知识'),
    (980000000000001012, 980000000000001000, 'CASE_ANALYSIS', '案例分析'),
    (980000000000001013, 980000000000001000, 'ESSAY', '论文');

INSERT INTO cm_syllabus_version (id, certification_id, version_name)
VALUES (980000000000001020, 980000000000001000, '结课演示考纲');

INSERT INTO cm_knowledge_point
    (id, syllabus_version_id, exam_subject_id, syllabus_number, syllabus_title, tree_depth,
     sort_order, importance, diagnostic_enabled, recommendation_enabled)
VALUES
    (980000000000001031, 980000000000001020, 980000000000001011, '1', 'HTTP 与事务', 1, 1, 2, true, true),
    (980000000000001032, 980000000000001020, 980000000000001012, '2', 'Web 应用案例', 1, 2, 2, true, true),
    (980000000000001033, 980000000000001020, 980000000000001013, '3', '架构论证', 1, 3, 2, true, true);

INSERT INTO cm_question (id, question_code, exam_subject_id, evidence_group_key)
SELECT 980000000000001100 + seq, 'Q' || lpad((980000000000001100 + seq)::text, 19, '0'),
       980000000000001010 + subject_no, 'COURSE-DEMO-' || seq
FROM demo_question;

INSERT INTO cm_question_revision
    (id, question_id, revision_no, status, question_type, difficulty, estimated_seconds, stem,
     answer, analysis, source_type, source_name, content_hash, semantic_hash, knowledge_mapping_status, published_time)
SELECT 980000000000001200 + seq, 980000000000001100 + seq, 1, 'published', 'CHOICE', 'medium', 40, stem,
       jsonb_build_object('schema_version','1.0','answer_type','CHOICE','selection_mode','SINGLE','value',correct_option),
       analysis, 'manual', 'Web 应用开发课程原创演示题',
       encode(sha256(convert_to(stem, 'UTF8')), 'hex'),
       encode(sha256(convert_to('CHOICE' || chr(10) || stem || chr(10) ||
           (SELECT string_agg(o.body, chr(10) ORDER BY o.body COLLATE "C")
            FROM (VALUES (q.option_a), (q.option_b), (q.option_c), (q.option_d)) AS o(body)),
           'UTF8')), 'hex'), 'reviewed', now()
FROM demo_question q;

INSERT INTO cm_question_option (id, question_revision_id, option_label, option_text, sort_order)
SELECT 980000000000001300 + 4 * (q.seq - 1) + o.position,
       980000000000001200 + q.seq, o.label, o.body, o.position
FROM demo_question q
CROSS JOIN LATERAL
    (VALUES (1, 'A', q.option_a), (2, 'B', q.option_b), (3, 'C', q.option_c), (4, 'D', q.option_d))
    AS o(position, label, body);

INSERT INTO cm_question_knowledge
    (id, question_revision_id, question_id, knowledge_point_id, exam_subject_id, relation_role, sort_order)
SELECT 980000000000001400 + seq, 980000000000001200 + seq, 980000000000001100 + seq,
       980000000000001030 + subject_no, 980000000000001010 + subject_no, 'primary', 1
FROM demo_question;

INSERT INTO cm_collection
    (id, certification_id, syllabus_version_id, collection_code, collection_name, collection_type, status)
VALUES (980000000000001050, 980000000000001000, 980000000000001020, 'WEB_COURSE_FIRST_DIAGNOSTIC',
        'Web 应用开发首次诊断', 'FIRST_DIAGNOSTIC', '0');

INSERT INTO cm_collection_revision
    (id, collection_id, revision_no, status, question_count, total_report_score, duration_minutes,
     pause_allowed, published_time, collection_name, collection_type, certification_id, syllabus_version_id)
VALUES (980000000000001051, 980000000000001050, 1, 'published', 10, 10, 10, true, now(),
        'Web 应用开发首次诊断', 'FIRST_DIAGNOSTIC', 980000000000001000, 980000000000001020);

INSERT INTO cm_collection_item
    (id, collection_revision_id, question_revision_id, item_order, report_score, answer_schema)
SELECT 980000000000001500 + q.seq, 980000000000001051, r.id, q.seq, 1, r.answer
FROM demo_question q
JOIN cm_question_revision r ON r.id = 980000000000001200 + q.seq;

INSERT INTO cm_collection_current (collection_id, collection_revision_id, purpose_code)
VALUES (980000000000001050, 980000000000001051, 'LEARNING');

-- The bundled student UI sends this local password-grant client ID.
INSERT INTO sys_client
    (id, client_id, client_key, client_secret, grant_type, device_type, active_timeout, timeout, status, del_flag)
VALUES (980000000000001060, 'certmuse-demo-web', 'certmuse-demo-web', gen_random_uuid()::text,
        'password', 'pc', 1800, 86400, '0', '0');

-- Accounts for a fresh course-demo database.
UPDATE sys_user
SET password = '$2a$10$QzWV1VP63Z4ajd8ssdLrWucq5vqZ1u2gEm8KDyGKm1DOXljF4JAiS', nick_name = '课程演示管理员', update_time = now()
WHERE user_id = 1761100000000000001 AND user_name = 'admin';

INSERT INTO sys_user (user_id, user_name, nick_name, password, create_by, create_time, remark)
VALUES (980000000000001061, 'coursestudent', '课程演示学员', '$2a$10$x9vDPTOxiJAyjQnXs0g6G.JBluNdi3HmmRt5EsmhXsPWPsBkfFZk2',
        0, now(), '课程验收用学员');

INSERT INTO sys_user_role (user_id, role_id)
VALUES (980000000000001061,
        (SELECT role_id FROM sys_role WHERE role_key = 'student' AND entry_type = 'LEARNING'
         AND status = '0' AND del_flag = '0'));

COMMIT;
