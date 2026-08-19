INSERT INTO orders (
    id,
    owner_id,
    item,
    status,
    ordered_at,
    eta,
    cost
) VALUES
    (
        '12345',
        'user1',
        '무선 이어폰',
        'SHIPPING',
        DATE '2026-07-26',
        DATE '2026-07-30',
        52000.00
    ),
    (
        '12346',
        'user1',
        'USB-C 케이블',
        'DELIVERED',
        DATE '2026-07-15',
        DATE '2026-07-18',
        4000.00
    ),
    (
        '12347',
        'user1',
        '기계식 키보드',
        'PREPARING',
        DATE '2026-07-28',
        DATE '2026-08-01',
        98000.00
    ),
    (
        '99999',
        'user2',
        '노트북 스탠드',
        'PAID',
        DATE '2026-07-27',
        DATE '2026-08-02',
        21000.00
    );