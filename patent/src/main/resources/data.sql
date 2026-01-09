INSERT INTO sys_dept (dept_name, leader_id, status, dept_num) VALUES
                                                                  ('研发部',        1, 1, 28),
                                                                  ('产品部',        2, 1, 12),
                                                                  ('运营部',        3, 1, 16),
                                                                  ('市场部',        4, 1, 10),
                                                                  ('财务部',        5, 1,  6),
                                                                  ('法务部',        6, 1,  5),
                                                                  ('已停用-旧事业部',7, 0,  3);

/* 1) 找到研发部 dept_id */
SET @rd_dept_id := (
    SELECT dept_id
    FROM sys_dept
    WHERE dept_name = '研发部'
    ORDER BY dept_id
    LIMIT 1
);

/* 可选：确保研发部 leader_id = 1（如果你之前插入时不是 1） */
UPDATE sys_dept
SET leader_id = 1
WHERE dept_id = @rd_dept_id;

/* 2) 先准备一个“通用密码”假值（示例用 MD5('123456')，长度足够放进 VARCHAR(100)）
      你也可以替换成你项目实际的加密/哈希格式 */
SET @pwd := 'e10adc3949ba59abbe56e057f20f883e';

/* 3) 插入 leader（只有一个 leader：user_id=1, role_code=2）
      - 用 ON DUPLICATE KEY UPDATE 保证重复执行也不会报错 */
INSERT INTO sys_user
(user_id, user_name, real_name, password, phone, email, status, role_code, gender, position)
VALUES
    (1, 'rd.leader', '研发负责人', @pwd, NULL, 'rd.leader@example.com', 1, 2, 1, '研发部负责人')
ON DUPLICATE KEY UPDATE
                     user_name = VALUES(user_name),
                     real_name = VALUES(real_name),
                     password  = VALUES(password),
                     phone     = VALUES(phone),
                     email     = VALUES(email),
                     status    = VALUES(status),
                     role_code = VALUES(role_code),
                     gender    = VALUES(gender),
                     position  = VALUES(position);

/* 4) 插入普通研发用户（user_id 从 8 开始；role_code=0；phone=NULL） */
INSERT INTO sys_user
(user_id, user_name, real_name, password, phone, email, status, role_code, gender, position)
VALUES
    (8 , 'rd.user08', '李雷',   @pwd, NULL, 'rd.user08@example.com', 1, 0, 1, '研发工程师'),
    (9 , 'rd.user09', '韩梅梅', @pwd, NULL, 'rd.user09@example.com', 1, 0, 2, '研发工程师'),
    (10, 'rd.user10', '王强',   @pwd, NULL, 'rd.user10@example.com', 1, 0, 1, '后端工程师'),
    (11, 'rd.user11', '赵敏',   @pwd, NULL, 'rd.user11@example.com', 1, 0, 2, '前端工程师'),
    (12, 'rd.user12', '陈晨',   @pwd, NULL, 'rd.user12@example.com', 1, 0, 1, '测试工程师'),
    (13, 'rd.user13', '孙浩',   @pwd, NULL, 'rd.user13@example.com', 1, 0, 1, '研发工程师'),
    (14, 'rd.user14', '周雪',   @pwd, NULL, 'rd.user14@example.com', 1, 0, 2, '研发工程师'),
    (15, 'rd.user15', '吴迪',   @pwd, NULL, 'rd.user15@example.com', 1, 0, 1, '运维工程师'),
    (16, 'rd.user16', '郑爽',   @pwd, NULL, 'rd.user16@example.com', 1, 0, 2, '数据工程师'),
    (17, 'rd.user17', '刘洋',   @pwd, NULL, 'rd.user17@example.com', 1, 0, 1, '算法工程师'),
    (18, 'rd.user18', '许倩',   @pwd, NULL, 'rd.user18@example.com', 1, 0, 2, '算法工程师'),
    (19, 'rd.user19', '何磊',   @pwd, NULL, 'rd.user19@example.com', 1, 0, 1, '研发工程师'),
    (20, 'rd.user20', '蒋欣',   @pwd, NULL, 'rd.user20@example.com', 1, 0, 2, '研发工程师'),
    (21, 'rd.user21', '高鹏',   @pwd, NULL, 'rd.user21@example.com', 1, 0, 1, '研发工程师'),
    (22, 'rd.user22', '邓佳',   @pwd, NULL, 'rd.user22@example.com', 1, 0, 2, '研发工程师')
ON DUPLICATE KEY UPDATE
                     user_name = VALUES(user_name),
                     real_name = VALUES(real_name),
                     password  = VALUES(password),
                     phone     = VALUES(phone),
                     email     = VALUES(email),
                     status    = VALUES(status),
                     role_code = VALUES(role_code),
                     gender    = VALUES(gender),
                     position  = VALUES(position);

/* 5) 关联到研发部（重复执行也不报错） */
INSERT IGNORE INTO dept_user_relation (dept_id, user_id) VALUES
                                                             (@rd_dept_id, 1),
                                                             (@rd_dept_id, 8),
                                                             (@rd_dept_id, 9),
                                                             (@rd_dept_id, 10),
                                                             (@rd_dept_id, 11),
                                                             (@rd_dept_id, 12),
                                                             (@rd_dept_id, 13),
                                                             (@rd_dept_id, 14),
                                                             (@rd_dept_id, 15),
                                                             (@rd_dept_id, 16),
                                                             (@rd_dept_id, 17),
                                                             (@rd_dept_id, 18),
                                                             (@rd_dept_id, 19),
                                                             (@rd_dept_id, 20),
                                                             (@rd_dept_id, 21),
                                                             (@rd_dept_id, 22);

/* 可选：把研发部人数同步一下（这里是 1 + 15 = 16 人） */
UPDATE sys_dept
SET dept_num = 16
WHERE dept_id = @rd_dept_id;
