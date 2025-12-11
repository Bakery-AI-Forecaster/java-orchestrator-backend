-- =======================================================
-- 1. ТАБЛИЦА ПОЛЬЗОВАТЕЛЕЙ (Security)
-- =======================================================
CREATE TABLE users (
        id BIGSERIAL PRIMARY KEY,
        username VARCHAR(50) NOT NULL UNIQUE, -- Логин уникален
        password VARCHAR(255) NOT NULL,       -- Хеш пароля
        role VARCHAR(20) NOT NULL             -- MANAGER, ADMIN
);

-- Индекс для быстрого поиска пользователя при логине
CREATE INDEX idx_users_username ON users(username);


-- =======================================================
-- 2. СПРАВОЧНИКИ (Продукция и Ингредиенты)
-- =======================================================

-- Продукция (Товары, которые печем)
CREATE TABLE product (
        id BIGSERIAL PRIMARY KEY,
        sku VARCHAR(50) NOT NULL UNIQUE,      -- Артикул (бизнес-ключ)
        name VARCHAR(255) NOT NULL,
        price DECIMAL(19, 2)                  -- Денежный формат
);

-- Индекс для быстрого поиска товара по SKU (используется при импорте продаж)
CREATE INDEX idx_product_sku ON product(sku);


-- Ингредиенты (Сырье, которое закупаем)
CREATE TABLE ingredient (
        id BIGSERIAL PRIMARY KEY,
        name VARCHAR(255) NOT NULL,
        unit VARCHAR(20) NOT NULL,            -- кг, л, шт
        cost_per_unit DECIMAL(19, 2)          -- Ориентировочная цена закупки
);


-- =======================================================
-- 3. ТЕХНОЛОГИЧЕСКИЕ КАРТЫ (Рецепты)
-- =======================================================
CREATE TABLE recipe (
        id BIGSERIAL PRIMARY KEY,
        product_id BIGINT NOT NULL,
        ingredient_id BIGINT NOT NULL,
        quantity DOUBLE PRECISION NOT NULL,   -- Сколько сырья на 1 ед. продукта

        CONSTRAINT fk_recipe_product FOREIGN KEY (product_id) REFERENCES product (id),
        CONSTRAINT fk_recipe_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredient (id)
);

-- Индекс нужен, чтобы быстро найти "Из чего состоит круассан?" (JOIN по product_id)
CREATE INDEX idx_recipe_product_id ON recipe(product_id);


-- =======================================================
-- 4. ОПЕРАЦИОННЫЕ ДАННЫЕ (История продаж)
-- =======================================================
CREATE TABLE fact_sale (
        id BIGSERIAL PRIMARY KEY,
        date DATE NOT NULL,
        product_id BIGINT NOT NULL,
        quantity INTEGER NOT NULL,

        CONSTRAINT fk_fact_sale_product FOREIGN KEY (product_id) REFERENCES product (id)
);

-- Индекс по дате критически важен для выборки истории "за последние 30 дней" для ML
CREATE INDEX idx_fact_sale_date ON fact_sale(date);
-- Индекс по продукту для аналитики продаж конкретного товара
CREATE INDEX idx_fact_sale_product_id ON fact_sale(product_id);


-- =======================================================
-- 5. ПЛАНИРОВАНИЕ (Результат работы системы)
-- =======================================================

-- Шапка плана (Заказ на конкретную дату)
CREATE TABLE forecast_plan (
        id BIGSERIAL PRIMARY KEY,
        date DATE NOT NULL,                   -- На какую дату прогноз
        created_at TIMESTAMP DEFAULT NOW(),   -- Когда сформирован
        status VARCHAR(50) NOT NULL           -- DRAFT, APPROVED, SENT_TO_1C
);

-- Индекс для поиска плана на конкретный день (чтобы не создавать дубли)
CREATE INDEX idx_forecast_plan_date ON forecast_plan(date);


-- Детали плана: ПРОИЗВОДСТВО (Сколько печь)
CREATE TABLE forecast_item (
        id BIGSERIAL PRIMARY KEY,
        plan_id BIGINT NOT NULL,
        product_id BIGINT NOT NULL,
        predicted_quantity INTEGER NOT NULL,  -- Прогноз ML
        approved_quantity INTEGER NOT NULL,   -- Факт (после правки менеджером)

        CONSTRAINT fk_fi_plan FOREIGN KEY (plan_id) REFERENCES forecast_plan (id),
        CONSTRAINT fk_fi_product FOREIGN KEY (product_id) REFERENCES product (id)
);

-- Индекс для быстрой загрузки всех строк конкретного плана
CREATE INDEX idx_forecast_item_plan_id ON forecast_item(plan_id);


-- Детали плана: ЗАКУПКИ (Сколько покупать сырья)
CREATE TABLE procurement_item (
        id BIGSERIAL PRIMARY KEY,
        plan_id BIGINT NOT NULL,
        ingredient_id BIGINT NOT NULL,
        quantity DOUBLE PRECISION NOT NULL,   -- Рассчитанное кол-во

        CONSTRAINT fk_pi_plan FOREIGN KEY (plan_id) REFERENCES forecast_plan (id),
        CONSTRAINT fk_pi_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredient (id)
);

-- Индекс для быстрой загрузки списка закупок для плана
CREATE INDEX idx_procurement_item_plan_id ON procurement_item(plan_id);