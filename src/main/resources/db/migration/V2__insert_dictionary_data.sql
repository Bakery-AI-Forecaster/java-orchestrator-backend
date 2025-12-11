-- =======================================================
-- 1. ПОЛЬЗОВАТЕЛИ
-- =======================================================
-- Логин: manager, Пароль: password
INSERT INTO users (username, password, role)
VALUES ('manager', '$2a$10$slYQmyNdGzTn7ZLBXBChFOC9f6kFjAqPhccnP6DxlWXx2lPk1C3G6', 'MANAGER');


-- =======================================================
-- 2. ИНГРЕДИЕНТЫ (Сырье)
-- =======================================================
INSERT INTO ingredient (name, unit, cost_per_unit) VALUES
        ('Мука Пшеничная', 'кг', 45.00),
        ('Мука Ржаная', 'кг', 38.00),
        ('Сахар', 'кг', 70.00),
        ('Соль', 'кг', 15.00),
        ('Масло сливочное', 'кг', 750.00),
        ('Яйцо куриное', 'шт', 12.00),
        ('Молоко', 'л', 80.00),
        ('Дрожжи', 'кг', 200.00),
        ('Шоколад кондитерский', 'кг', 900.00),
        ('Начинка Мясная (Курица)', 'кг', 450.00),
        ('Начинка Капустная', 'кг', 120.00),
        ('Зерно Кофейное', 'кг', 1400.00);


-- =======================================================
-- 3. ПРОДУКЦИЯ (Товары из JSON)
-- =======================================================
INSERT INTO product (sku, name, price) VALUES
        ('BR-001', 'Хлеб Пшеничный (нарезка)', 45.00),
        ('BR-002', 'Хлеб Ржаной', 55.00),
        ('BG-001', 'Багет Французский', 65.00),
        ('CR-001', 'Круассан классический', 120.00),
        ('CR-002', 'Круассан с шоколадом', 140.00),
        ('DN-001', 'Пончик клубничный', 80.00),
        ('DN-002', 'Пончик шоколадный', 80.00),
        ('PT-001', 'Пирожок с капустой', 50.00),
        ('PT-002', 'Курник (с курицей)', 85.00),
        ('CK-001', 'Торт Наполеон (кусок)', 250.00),
        ('CK-002', 'Торт Медовик (кусок)', 240.00),
        ('CK-FULL', 'Торт Праздничный (целый)', 1500.00),
        ('EC-001', 'Эклер ванильный', 110.00),
        ('CF-001', 'Кофе Капучино 0.3', 150.00),
        ('CF-002', 'Кофе Латте 0.4', 170.00);


-- =======================================================
-- 4. РЕЦЕПТЫ (Полный список)
-- =======================================================

-- 1. BR-001 Хлеб Пшеничный (Мука, Дрожжи, Соль, Сахар)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='BR-001'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.400),
        ((SELECT id FROM product WHERE sku='BR-001'), (SELECT id FROM ingredient WHERE name='Дрожжи'), 0.005),
        ((SELECT id FROM product WHERE sku='BR-001'), (SELECT id FROM ingredient WHERE name='Соль'), 0.005),
        ((SELECT id FROM product WHERE sku='BR-001'), (SELECT id FROM ingredient WHERE name='Сахар'), 0.010);

-- 2. BR-002 Хлеб Ржаной (Ржаная, Пшеничная, Соль, Дрожжи)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='BR-002'), (SELECT id FROM ingredient WHERE name='Мука Ржаная'), 0.300),
        ((SELECT id FROM product WHERE sku='BR-002'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.100),
        ((SELECT id FROM product WHERE sku='BR-002'), (SELECT id FROM ingredient WHERE name='Дрожжи'), 0.006),
        ((SELECT id FROM product WHERE sku='BR-002'), (SELECT id FROM ingredient WHERE name='Соль'), 0.005);

-- 3. BG-001 Багет (Мука, Дрожжи, Соль, Масло немного)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='BG-001'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.250),
        ((SELECT id FROM product WHERE sku='BG-001'), (SELECT id FROM ingredient WHERE name='Дрожжи'), 0.004),
        ((SELECT id FROM product WHERE sku='BG-001'), (SELECT id FROM ingredient WHERE name='Соль'), 0.003),
        ((SELECT id FROM product WHERE sku='BG-001'), (SELECT id FROM ingredient WHERE name='Масло сливочное'), 0.010);

-- 4. CR-001 Круассан классический (Мука, Масло, Сахар, Яйцо, Дрожжи)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='CR-001'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.060),
        ((SELECT id FROM product WHERE sku='CR-001'), (SELECT id FROM ingredient WHERE name='Масло сливочное'), 0.040), -- Масла много
        ((SELECT id FROM product WHERE sku='CR-001'), (SELECT id FROM ingredient WHERE name='Сахар'), 0.010),
        ((SELECT id FROM product WHERE sku='CR-001'), (SELECT id FROM ingredient WHERE name='Яйцо куриное'), 0.200), -- Смазка
        ((SELECT id FROM product WHERE sku='CR-001'), (SELECT id FROM ingredient WHERE name='Дрожжи'), 0.002);

-- 5. CR-002 Круассан с шоколадом (То же + Шоколад)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='CR-002'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.060),
        ((SELECT id FROM product WHERE sku='CR-002'), (SELECT id FROM ingredient WHERE name='Масло сливочное'), 0.040),
        ((SELECT id FROM product WHERE sku='CR-002'), (SELECT id FROM ingredient WHERE name='Шоколад кондитерский'), 0.020),
        ((SELECT id FROM product WHERE sku='CR-002'), (SELECT id FROM ingredient WHERE name='Яйцо куриное'), 0.200);

-- 6. DN-001 Пончик клубничный (Мука, Сахар, Яйцо, Масло, Молоко)
-- Вместо клубники используем сахар как глазурь (упрощение)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='DN-001'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.050),
        ((SELECT id FROM product WHERE sku='DN-001'), (SELECT id FROM ingredient WHERE name='Сахар'), 0.030),
        ((SELECT id FROM product WHERE sku='DN-001'), (SELECT id FROM ingredient WHERE name='Яйцо куриное'), 0.500),
        ((SELECT id FROM product WHERE sku='DN-001'), (SELECT id FROM ingredient WHERE name='Молоко'), 0.020),
        ((SELECT id FROM product WHERE sku='DN-001'), (SELECT id FROM ingredient WHERE name='Масло сливочное'), 0.010);

-- 7. DN-002 Пончик шоколадный (Мука, Сахар, Яйцо, Молоко, Шоколад)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='DN-002'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.050),
        ((SELECT id FROM product WHERE sku='DN-002'), (SELECT id FROM ingredient WHERE name='Сахар'), 0.010),
        ((SELECT id FROM product WHERE sku='DN-002'), (SELECT id FROM ingredient WHERE name='Яйцо куриное'), 0.500),
        ((SELECT id FROM product WHERE sku='DN-002'), (SELECT id FROM ingredient WHERE name='Шоколад кондитерский'), 0.025);

-- 8. PT-001 Пирожок с капустой (Мука, Начинка, Яйцо, Масло)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='PT-001'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.050),
        ((SELECT id FROM product WHERE sku='PT-001'), (SELECT id FROM ingredient WHERE name='Начинка Капустная'), 0.045),
        ((SELECT id FROM product WHERE sku='PT-001'), (SELECT id FROM ingredient WHERE name='Яйцо куриное'), 0.100), -- В тесто
        ((SELECT id FROM product WHERE sku='PT-001'), (SELECT id FROM ingredient WHERE name='Масло сливочное'), 0.005);

-- 9. PT-002 Курник (Мука, Начинка мясная, Яйцо, Масло)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='PT-002'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.060),
        ((SELECT id FROM product WHERE sku='PT-002'), (SELECT id FROM ingredient WHERE name='Начинка Мясная (Курица)'), 0.060),
        ((SELECT id FROM product WHERE sku='PT-002'), (SELECT id FROM ingredient WHERE name='Масло сливочное'), 0.010),
        ((SELECT id FROM product WHERE sku='PT-002'), (SELECT id FROM ingredient WHERE name='Яйцо куриное'), 0.100);

-- 10. CK-001 Торт Наполеон (Мука, Масло, Молоко, Сахар, Яйцо)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='CK-001'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.080),
        ((SELECT id FROM product WHERE sku='CK-001'), (SELECT id FROM ingredient WHERE name='Масло сливочное'), 0.060),
        ((SELECT id FROM product WHERE sku='CK-001'), (SELECT id FROM ingredient WHERE name='Молоко'), 0.050), -- Заварной крем
        ((SELECT id FROM product WHERE sku='CK-001'), (SELECT id FROM ingredient WHERE name='Сахар'), 0.040),
        ((SELECT id FROM product WHERE sku='CK-001'), (SELECT id FROM ingredient WHERE name='Яйцо куриное'), 1.000);

-- 11. CK-002 Торт Медовик (Мука, Масло, Сахар, Яйцо)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='CK-002'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.080),
        ((SELECT id FROM product WHERE sku='CK-002'), (SELECT id FROM ingredient WHERE name='Масло сливочное'), 0.050),
        ((SELECT id FROM product WHERE sku='CK-002'), (SELECT id FROM ingredient WHERE name='Сахар'), 0.050), -- Типа мед
        ((SELECT id FROM product WHERE sku='CK-002'), (SELECT id FROM ingredient WHERE name='Яйцо куриное'), 1.000);

-- 12. CK-FULL Торт Праздничный (Всего понемногу x10)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='CK-FULL'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.800),
        ((SELECT id FROM product WHERE sku='CK-FULL'), (SELECT id FROM ingredient WHERE name='Масло сливочное'), 0.600),
        ((SELECT id FROM product WHERE sku='CK-FULL'), (SELECT id FROM ingredient WHERE name='Сахар'), 0.500),
        ((SELECT id FROM product WHERE sku='CK-FULL'), (SELECT id FROM ingredient WHERE name='Яйцо куриное'), 8.000),
        ((SELECT id FROM product WHERE sku='CK-FULL'), (SELECT id FROM ingredient WHERE name='Шоколад кондитерский'), 0.200);

-- 13. EC-001 Эклер (Мука, Яйцо, Молоко, Масло, Сахар)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='EC-001'), (SELECT id FROM ingredient WHERE name='Мука Пшеничная'), 0.020),
        ((SELECT id FROM product WHERE sku='EC-001'), (SELECT id FROM ingredient WHERE name='Яйцо куриное'), 1.500),
        ((SELECT id FROM product WHERE sku='EC-001'), (SELECT id FROM ingredient WHERE name='Молоко'), 0.050),
        ((SELECT id FROM product WHERE sku='EC-001'), (SELECT id FROM ingredient WHERE name='Масло сливочное'), 0.020),
        ((SELECT id FROM product WHERE sku='EC-001'), (SELECT id FROM ingredient WHERE name='Сахар'), 0.010);

-- 14. CF-001 Кофе Капучино (Зерно + Молоко)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='CF-001'), (SELECT id FROM ingredient WHERE name='Зерно Кофейное'), 0.018),
        ((SELECT id FROM product WHERE sku='CF-001'), (SELECT id FROM ingredient WHERE name='Молоко'), 0.150);

-- 15. CF-002 Кофе Латте (Зерно + Больше Молока)
INSERT INTO recipe (product_id, ingredient_id, quantity) VALUES
        ((SELECT id FROM product WHERE sku='CF-002'), (SELECT id FROM ingredient WHERE name='Зерно Кофейное'), 0.018),
        ((SELECT id FROM product WHERE sku='CF-002'), (SELECT id FROM ingredient WHERE name='Молоко'), 0.250);