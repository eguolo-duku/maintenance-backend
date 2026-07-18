-- Seed categories
INSERT INTO request_categories (name, description) VALUES
    ('Electrical',          'Faulty wiring, power outages, broken sockets'),
    ('Plumbing',            'Leaking pipes, blocked drains, water supply issues'),
    ('Furniture',           'Damaged chairs, tables, shelves, or doors'),
    ('Internet / Network',  'Wi-Fi outages, network port issues, connectivity problems'),
    ('Classroom Equipment', 'Projectors, whiteboards, air conditioning, lighting'),
    ('Hostel',              'Hostel room maintenance and general repairs'),
    ('Cleaning',            'Sanitation and general cleaning requests'),
    ('Other',               'General maintenance not covered by other categories');

-- Seed admin user (password: Admin@1234 — bcrypt encoded)
INSERT INTO users (name, email, password, role, department) VALUES
    ('System Administrator',
     'admin@university.edu',
     '$2a$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
     'ADMIN',
     'IT Department');
