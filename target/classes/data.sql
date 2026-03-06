insert into hotels(id, name, city, address) values
(1, 'Ocean View', 'Goa', 'Calangute Beach Road'),
(2, 'City Comfort', 'Bengaluru', 'MG Road')
on conflict (id) do nothing;

insert into rooms(id, hotel_id, room_number, room_type, capacity, nightly_rate, active) values
(101, 1, 'G101', 'STANDARD', 2, 3500.00, true),
(102, 1, 'G102', 'DELUXE', 3, 5000.00, true),
(201, 2, 'B201', 'STANDARD', 2, 4000.00, true),
(202, 2, 'B202', 'SUITE', 4, 9000.00, true)
on conflict (id) do nothing;
