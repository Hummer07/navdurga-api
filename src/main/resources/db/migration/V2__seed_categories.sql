insert into category (name) values
    ('Saree'),
    ('Lehenga'),
    ('Suit / Salwar'),
    ('Dupatta'),
    ('Kids Wear'),
    ('Gents Wear')
on conflict (name) do nothing;
