-- Seed data for local dev/test startup
-- Matches current entity model:
-- Journal(name, start_date, end_date, ownerUsername)
-- Receipt(name, date, amount, journal_id)

INSERT INTO journal ( name, start_date, end_date, ownerUsername)
VALUES ( 'Haushalt Februar', DATE '2026-02-01', DATE '2026-02-28', 'user1');

INSERT INTO journal ( name, start_date, end_date, ownerUsername)
VALUES ( 'Urlaub 2026', DATE '2026-07-01', DATE '2026-07-14', 'user1');

INSERT INTO journal ( name, start_date, end_date, ownerUsername)
VALUES ( 'Studium', DATE '2026-03-01', DATE '2026-09-30', 'user2');

INSERT INTO receipt (name, date, amount, journal_id)
VALUES (
  'Supermarkt',
  DATE '2026-02-03',
  -42.90,
  (SELECT id FROM journal WHERE name = 'Haushalt Februar')
);

INSERT INTO receipt (name, date, amount, journal_id)
VALUES (
  'Bahnfahrt',
  DATE '2026-02-05',
  -19.99,
  (SELECT id FROM journal WHERE name = 'Haushalt Februar')
);

INSERT INTO receipt (name, date, amount, journal_id)
VALUES (
  'Hotel',
  DATE '2026-07-04',
  -299.00,
  (SELECT id FROM journal WHERE name = 'Urlaub 2026')
);
