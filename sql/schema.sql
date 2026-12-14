-- ============================================================
-- 个性化健康饮食系统 建表脚本（MySQL 8.x）
-- 数据库：health_diet
-- 关联关系：1:1（用户-健康档案）、1:N（用户-记录/计划/体测）、M:N（食谱-食材、食谱-标签）
-- ============================================================
DROP DATABASE IF EXISTS health_diet;
CREATE DATABASE health_diet DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE health_diet;

-- 1. 系统用户（管理员与普通用户共用，role 区分）
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录名',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
    nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN/USER',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用 0 禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='系统用户表';

-- 2. 健康档案（与用户 1:1，user_id 唯一）
CREATE TABLE user_profile (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    user_id        BIGINT      NOT NULL COMMENT '用户ID',
    gender         VARCHAR(10) DEFAULT 'MALE' COMMENT 'MALE/FEMALE',
    age            INT         DEFAULT NULL,
    height         DECIMAL(5,1) DEFAULT NULL COMMENT '身高 cm',
    weight         DECIMAL(5,1) DEFAULT NULL COMMENT '体重 kg',
    activity_level VARCHAR(20) DEFAULT 'LIGHT' COMMENT 'SEDENTARY/LIGHT/MODERATE/ACTIVE',
    goal           VARCHAR(20) DEFAULT 'KEEP' COMMENT 'LOSE/KEEP/GAIN',
    allergy        VARCHAR(200) DEFAULT NULL COMMENT '过敏或忌口',
    disease        VARCHAR(200) DEFAULT NULL COMMENT '慢性病',
    bmi            DECIMAL(4,1) DEFAULT NULL COMMENT '由身高体重计算',
    target_calorie INT         DEFAULT NULL COMMENT '每日目标热量 kcal',
    target_protein DECIMAL(6,1) DEFAULT NULL COMMENT '蛋白质目标 g',
    target_fat     DECIMAL(6,1) DEFAULT NULL COMMENT '脂肪目标 g',
    target_carb    DECIMAL(6,1) DEFAULT NULL COMMENT '碳水目标 g',
    create_time    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_profile_user (user_id),
    CONSTRAINT fk_profile_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB COMMENT='健康档案表';

-- 3. 食材（营养成分以每 100g 计）
CREATE TABLE ingredient (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL COMMENT '食材名称',
    category    VARCHAR(20) DEFAULT NULL COMMENT '谷物/肉类/蛋奶/蔬菜/水果等',
    calorie     DECIMAL(6,1) DEFAULT 0 COMMENT '热量 kcal/100g',
    protein     DECIMAL(5,1) DEFAULT 0,
    fat         DECIMAL(5,1) DEFAULT 0,
    carb        DECIMAL(5,1) DEFAULT 0,
    sodium      DECIMAL(6,1) DEFAULT 0 COMMENT '钠 mg/100g',
    unit        VARCHAR(10) DEFAULT 'g',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_ing_name (name),
    KEY idx_ing_category (category)
) ENGINE=InnoDB COMMENT='食材表';

-- 4. 食谱（营养值按一份汇总）
CREATE TABLE recipe (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    name          VARCHAR(80) NOT NULL,
    meal_type     VARCHAR(20) NOT NULL COMMENT 'BREAKFAST/LUNCH/DINNER',
    description   VARCHAR(500) DEFAULT NULL,
    steps         TEXT COMMENT '做法',
    suitable      VARCHAR(200) DEFAULT NULL COMMENT '适宜人群',
    total_calorie DECIMAL(7,1) DEFAULT 0 COMMENT '一份热量 kcal',
    protein       DECIMAL(6,1) DEFAULT 0,
    fat           DECIMAL(6,1) DEFAULT 0,
    carb          DECIMAL(6,1) DEFAULT 0,
    cook_time     INT         DEFAULT 0 COMMENT '耗时分钟',
    create_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_recipe_meal (meal_type),
    KEY idx_recipe_name (name)
) ENGINE=InnoDB COMMENT='食谱表';

-- 5. 食谱-食材（多对多中间表）
CREATE TABLE recipe_ingredient (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    recipe_id     BIGINT NOT NULL,
    ingredient_id BIGINT NOT NULL,
    amount        DECIMAL(7,1) NOT NULL COMMENT '用量克数',
    PRIMARY KEY (id),
    UNIQUE KEY uk_recipe_ing (recipe_id, ingredient_id),
    KEY idx_ri_ing (ingredient_id),
    CONSTRAINT fk_ri_recipe FOREIGN KEY (recipe_id) REFERENCES recipe (id),
    CONSTRAINT fk_ri_ing FOREIGN KEY (ingredient_id) REFERENCES ingredient (id)
) ENGINE=InnoDB COMMENT='食谱食材关联表';

-- 6. 标签
CREATE TABLE tag (
    id    BIGINT NOT NULL AUTO_INCREMENT,
    name  VARCHAR(30) NOT NULL COMMENT '低脂/高蛋白/控糖等',
    color VARCHAR(20) DEFAULT '#409EFF',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_name (name)
) ENGINE=InnoDB COMMENT='食谱标签表';

-- 7. 食谱-标签（多对多中间表）
CREATE TABLE recipe_tag (
    id        BIGINT NOT NULL AUTO_INCREMENT,
    recipe_id BIGINT NOT NULL,
    tag_id    BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_rt (recipe_id, tag_id),
    KEY idx_rt_tag (tag_id),
    CONSTRAINT fk_rt_recipe FOREIGN KEY (recipe_id) REFERENCES recipe (id),
    CONSTRAINT fk_rt_tag FOREIGN KEY (tag_id) REFERENCES tag (id)
) ENGINE=InnoDB COMMENT='食谱标签关联表';

-- 8. 饮食记录（用户 1:N）
CREATE TABLE diet_record (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    record_date DATE   NOT NULL COMMENT '记录日期',
    meal_type   VARCHAR(20) NOT NULL COMMENT 'BREAKFAST/LUNCH/DINNER/SNACK',
    recipe_id   BIGINT DEFAULT NULL COMMENT '选了食谱时非空',
    food_name   VARCHAR(100) DEFAULT NULL,
    amount      DECIMAL(5,1) DEFAULT 1 COMMENT '份数',
    calorie     DECIMAL(7,1) DEFAULT 0,
    protein     DECIMAL(6,1) DEFAULT 0,
    fat         DECIMAL(6,1) DEFAULT 0,
    carb        DECIMAL(6,1) DEFAULT 0,
    remark      VARCHAR(200) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_record_user_date (user_id, record_date),
    KEY idx_record_recipe (recipe_id),
    CONSTRAINT fk_record_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_record_recipe FOREIGN KEY (recipe_id) REFERENCES recipe (id)
) ENGINE=InnoDB COMMENT='饮食记录表';

-- 9. 饮食计划（用户 1:N）
CREATE TABLE diet_plan (
    id             BIGINT NOT NULL AUTO_INCREMENT,
    user_id        BIGINT NOT NULL,
    plan_name      VARCHAR(80) DEFAULT NULL,
    start_date     DATE NOT NULL,
    end_date       DATE NOT NULL,
    target_calorie INT DEFAULT NULL,
    status         VARCHAR(20) DEFAULT 'ACTIVE',
    create_time    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_plan_user (user_id),
    CONSTRAINT fk_plan_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB COMMENT='饮食计划表';

-- 10. 计划明细（计划 1:N）
CREATE TABLE plan_item (
    id        BIGINT NOT NULL AUTO_INCREMENT,
    plan_id   BIGINT NOT NULL,
    plan_date DATE   NOT NULL,
    meal_type VARCHAR(20) NOT NULL,
    recipe_id BIGINT DEFAULT NULL,
    calorie   DECIMAL(7,1) DEFAULT 0,
    done      TINYINT NOT NULL DEFAULT 0 COMMENT '1 已打卡',
    PRIMARY KEY (id),
    KEY idx_item_plan (plan_id),
    KEY idx_item_recipe (recipe_id),
    CONSTRAINT fk_item_plan FOREIGN KEY (plan_id) REFERENCES diet_plan (id),
    CONSTRAINT fk_item_recipe FOREIGN KEY (recipe_id) REFERENCES recipe (id)
) ENGINE=InnoDB COMMENT='计划明细表';

-- 11. 体测记录（用户 1:N，供趋势图）
CREATE TABLE body_metric (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    record_date DATE   NOT NULL,
    weight      DECIMAL(5,1) DEFAULT NULL,
    body_fat    DECIMAL(4,1) DEFAULT NULL,
    bmi         DECIMAL(4,1) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_metric_user (user_id, record_date),
    CONSTRAINT fk_metric_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE=InnoDB COMMENT='体重体测记录表';
