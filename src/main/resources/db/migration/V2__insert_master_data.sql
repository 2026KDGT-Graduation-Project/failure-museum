-- 初期展示品を持つ運営ユーザー（FR-09）。IDは固定にする
INSERT INTO users (id, role) VALUES
    ('00000000-0000-0000-0000-000000000001', 'ADMIN');

INSERT INTO categories (id, name, sort_order) VALUES
    (1, '人間関係',   1),
    (2, '学校・仕事', 2),
    (3, '日常',       3),
    (4, '恋愛',       4);