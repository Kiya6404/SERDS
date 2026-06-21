-- SERDS Seed Data
-- Passwords stored as plain text for academic demo

-- Roles
INSERT IGNORE INTO roles(role_name) VALUES
    ('CALL_OPERATOR'),
    ('DISPATCHER'),
    ('RESPONDER'),
    ('ADMIN');

-- Users
INSERT IGNORE INTO users(user_id, full_name, username, password_hash, is_active, created_at) VALUES
    ('U-ADMIN', 'System Administrator',   'admin',       'admin123',    TRUE, NOW()),
    ('U-COORD', 'Tigist Haile',           'coordinator', 'coord123',    TRUE, NOW()),
    ('U-OP',    'Bereket Alemu',          'operator',    'operator123', TRUE, NOW()),
    ('U-DISP',  'Meron Tesfaye',          'dispatcher',  'dispatch123', TRUE, NOW()),
    ('U-AMB1',  'AAFDRMC Ambulance A-01', 'amb1',        'resp123',     TRUE, NOW()),
    ('U-AMB2',  'Red Cross Ambulance RC-01',  'amb2',        'resp123',     TRUE, NOW()),
    ('U-FIRE1', 'AAFDRMC Central Fire',   'fire1',       'resp123',     TRUE, NOW()),
    ('U-FIRE2', 'Kolfe Fire Station',     'fire2',       'resp123',     TRUE, NOW()),
    ('U-FIRE3', 'Akaki Kality Fire F-03', 'fire3',       'resp123',     TRUE, NOW()),
    ('U-FIRE4', 'Gullele Fire Station',   'fire4',       'resp123',     TRUE, NOW()),
    ('U-POL1',  'Arada Police Unit',      'police1',     'resp123',     TRUE, NOW()),
    ('U-POL2',  'Bole Police Unit',       'police2',     'resp123',     TRUE, NOW()),
    ('U-POL3',  'Kirkos Police Unit',     'police3',     'resp123',     TRUE, NOW()),
    ('U-POL4',  'Yeka Police Unit',       'police4',     'resp123',     TRUE, NOW()),
    ('U-POL5',  'Kolfe Police Unit',      'police5',     'resp123',     TRUE, NOW()),
    ('U-POL6',  'Akaki Police Unit',      'police6',     'resp123',     TRUE, NOW());

-- User Roles
INSERT IGNORE INTO user_roles(user_id, role_id)
    SELECT 'U-ADMIN', role_id FROM roles WHERE role_name = 'ADMIN';
INSERT IGNORE INTO user_roles(user_id, role_id)
    SELECT 'U-COORD', role_id FROM roles WHERE role_name IN ('CALL_OPERATOR','DISPATCHER');
INSERT IGNORE INTO user_roles(user_id, role_id)
    SELECT 'U-OP', role_id FROM roles WHERE role_name = 'CALL_OPERATOR';
INSERT IGNORE INTO user_roles(user_id, role_id)
    SELECT 'U-DISP', role_id FROM roles WHERE role_name = 'DISPATCHER';
INSERT IGNORE INTO user_roles(user_id, role_id)
    SELECT uid, role_id FROM roles,
    (SELECT 'U-AMB1' uid UNION SELECT 'U-AMB2'
     UNION SELECT 'U-FIRE1' UNION SELECT 'U-FIRE2' UNION SELECT 'U-FIRE3' UNION SELECT 'U-FIRE4'
     UNION SELECT 'U-POL1' UNION SELECT 'U-POL2' UNION SELECT 'U-POL3' UNION SELECT 'U-POL4' UNION SELECT 'U-POL5' UNION SELECT 'U-POL6') r
    WHERE roles.role_name = 'RESPONDER';

-- Citizen Profiles 
INSERT IGNORE INTO citizen_profiles(phone, full_name, sex, address, sub_city, emergency_contact) VALUES
    ('0911001001', 'Mekdes Alemu',      'Female', 'Bole Medhanialem, near church', 'Bole',             'Abel Alemu - 0911444555'),
    ('0911001002', 'Dawit Bekele',      'Male',   'Mexico Square, Kirkos',          'Kirkos',           'Saba Tesfaye - 0911666777'),
    ('0911001003', 'Selamawit Tadesse', 'Female', 'Piazza, Arada',                  'Arada',            'Hana Tadesse - 0911888999'),
    ('0911002001', 'Yonas Girma',       'Male',   'CMC Road, Yeka',                 'Yeka',             'Liya Girma - 0911123456'),
    ('0911003001', 'Abebe Kebede',      'Male',   'Akaki Market area',              'Akaki Kality',     'Genet Kebede - 0911345678');

-- Responder Units 
INSERT IGNORE INTO responder_units(unit_id, unit_name, agency_type, status, sub_city, latitude, longitude, assigned_responder_id) VALUES
    ('UNIT-AMB-01',  'AAFDRMC Ambulance A-01', 'AMBULANCE', 'AVAILABLE', 'Arada',         9.0373, 38.7530, 'U-AMB1'),
    ('UNIT-AMB-02',  'Red Cross Ambulance RC-01',  'AMBULANCE', 'AVAILABLE', 'Kirkos',    9.0104, 38.7538, 'U-AMB2'),
    ('UNIT-FIRE-01', 'AAFDRMC Central Fire F-01','FIRE',      'AVAILABLE', 'Arada',            9.0373, 38.7530, 'U-FIRE1'),
    ('UNIT-FIRE-02', 'Kolfe Fire Station F-02',  'FIRE',      'AVAILABLE', 'Kolfe Keranyo',    9.0064, 38.6817, 'U-FIRE2'),
    ('UNIT-FIRE-03', 'Akaki Kality Fire F-03',   'FIRE',      'AVAILABLE', 'Akaki Kality',     8.8863, 38.7800, 'U-FIRE3'),
    ('UNIT-FIRE-04', 'Gullele Fire Station F-04','FIRE',      'AVAILABLE', 'Gulele',           9.0701, 38.7200, 'U-FIRE4'),
    ('UNIT-POL-01',  'Arada Police P-01',        'POLICE',    'AVAILABLE', 'Arada',            9.0349, 38.7559, 'U-POL1'),
    ('UNIT-POL-02',  'Bole Police P-02',         'POLICE',    'AVAILABLE', 'Bole',             8.9937, 38.8087, 'U-POL2'),
    ('UNIT-POL-03',  'Kirkos Police P-03',       'POLICE',    'AVAILABLE', 'Kirkos',           9.0086, 38.7614, 'U-POL3'),
    ('UNIT-POL-04',  'Yeka Police P-04',         'POLICE',    'AVAILABLE', 'Yeka',             9.0457, 38.8190, 'U-POL4'),
    ('UNIT-POL-05',  'Kolfe Police P-05',        'POLICE',    'AVAILABLE', 'Kolfe Keranyo',    9.0076, 38.6969, 'U-POL5'),
    ('UNIT-POL-06',  'Akaki Police P-06',        'POLICE',    'AVAILABLE', 'Akaki Kality',     8.8924, 38.7993, 'U-POL6');

-- Default resources
INSERT IGNORE INTO unit_resources(unit_id, resource_type, quantity) VALUES
    ('UNIT-AMB-01', 'Oxygen Kit', 2),
    ('UNIT-AMB-01', 'Stretcher',  1),
    ('UNIT-AMB-01', 'AED',        1),
    ('UNIT-AMB-02', 'Oxygen Kit', 1),
    ('UNIT-AMB-02', 'First Aid Kit', 1),
    ('UNIT-FIRE-01','Water Tank 5000L', 1),
    ('UNIT-FIRE-01','Rescue Tools', 1),
    ('UNIT-FIRE-02','Water Tank 3000L', 1),
    ('UNIT-POL-01', 'Patrol Vehicle', 1),
    ('UNIT-POL-02', 'Patrol Vehicle', 1),
    ('UNIT-POL-03', 'Patrol Vehicle', 1);

-- Hospitals 
INSERT IGNORE INTO hospitals(hospital_id, name, sub_city, phone, latitude, longitude, available_beds, emergency_capacity, last_updated) VALUES
    ('HOSP-01', 'Tikur Anbessa Specialized Hospital',  'Lideta',           '0111239852', 9.0430, 38.7630, 14, 40, NOW()),
    ('HOSP-02', 'St. Paul Hospital Millennium Medical', 'Gulele',           '0111266532', 9.0576, 38.7432, 10, 25, NOW()),
    ('HOSP-03', 'Yekatit 12 Hospital Medical College',  'Arada',            '0111564163', 9.0302, 38.7497,  7, 20, NOW()),
    ('HOSP-04', 'Zewditu Memorial Hospital',            'Gulele',           '0111115354', 9.0398, 38.7408,  6, 15, NOW()),
    ('HOSP-05', 'Amanuel Mental Specialized Hospital',  'Addis Ketema',     '0111269714', 9.0306, 38.7222, 12, 30, NOW());

