-- Seed data. IDs are generated in insertion order (1, 2, 3 ...).

INSERT INTO departments (name, description) VALUES
    ('Social Media',          'Account management, community and engagement'),
    ('Content Production',    'Video, photo and copywriting'),
    ('Performance Marketing', 'Paid ads, targeting and analytics');

-- Employee passwords: 1234
INSERT INTO employees (full_name, email, password, role, experience_years, base_salary, department_id,
                       platform, followers_count, content_type, weekly_videos, ad_budget, conversion_rate) VALUES
    ('Aigerim Sadykova',   'aigerim@smm.kg', '1234', 'SMM_MANAGER',     4, 900.00, 1, 'Instagram', 120000, NULL, NULL, NULL, NULL),
    ('Nursultan Abdyrov',  'nursultan@smm.kg', '1234', 'SMM_MANAGER',   2, 750.00, 1, 'TikTok',     85000, NULL, NULL, NULL, NULL),
    ('Meerim Toktogulova', 'meerim@smm.kg',  '1234', 'CONTENT_CREATOR', 3, 700.00, 2, NULL, NULL, 'Reels',     6, NULL, NULL),
    ('Bekzat Osmonov',     'bekzat@smm.kg',  '1234', 'CONTENT_CREATOR', 1, 600.00, 2, NULL, NULL, 'Photo',     3, NULL, NULL),
    ('Dana Kasymova',      'dana@smm.kg',    '1234', 'CONTENT_CREATOR', 5, 850.00, 2, NULL, NULL, 'Copywriting', 4, NULL, NULL),
    ('Timur Asanov',       'timur@smm.kg',   '1234', 'TARGETOLOGIST',   6, 1000.00, 3, NULL, NULL, NULL, NULL, 5000.00, 4.20),
    ('Aliya Jumabaeva',    'aliya@smm.kg',   '1234', 'TARGETOLOGIST',   2, 800.00, 3, NULL, NULL, NULL, NULL, 2500.00, 3.10);

INSERT INTO projects (name, client_name, budget, status, deadline, description) VALUES
    ('Winter Sale Campaign', 'Bishkek Mall',      4500.00, 'ACTIVE',    DATE '2027-01-15', 'Holiday promo across Instagram and TikTok'),
    ('Brand Launch',         'Ala-Too Coffee',    3000.00, 'PLANNED',   DATE '2027-02-28', 'New coffee brand: identity, first 30 posts, launch ads'),
    ('Student Recruitment',  'Lingua School',      2000.00, 'ACTIVE',    DATE '2027-01-31', 'Reels series and lead ads for an English school'),
    ('Autumn Collection',    'Nomad Wear',        3500.00, 'COMPLETED', DATE '2026-11-01', 'Lookbook shooting and influencer posts');

INSERT INTO project_members (project_id, employee_id) VALUES
    (1, 1), (1, 3), (1, 6),
    (2, 2), (2, 5),
    (3, 1), (3, 3), (3, 7),
    (4, 4), (4, 5), (4, 6);

INSERT INTO employee_requests (employee_id, title, description, priority, status, admin_comment, created_at) VALUES
    (3, 'New ring light',       'The current one broke during the last shooting',  'HIGH',   'PENDING',  NULL, TIMESTAMP '2026-12-15 10:30:00'),
    (1, 'Day off on Dec 24',    'Family event',                                      'MEDIUM', 'PENDING',  NULL, TIMESTAMP '2026-12-16 09:00:00'),
    (6, 'Increase ad budget',   'Winter Sale ads perform well, need +500$',          'HIGH',   'APPROVED', 'Approved for Winter Sale only', TIMESTAMP '2026-12-10 14:00:00'),
    (4, 'Canva Pro license',    'For faster design work',                            'LOW',    'REJECTED', 'Use the shared team account', TIMESTAMP '2026-12-01 11:15:00'),
    (7, 'Analytics course',     'Meta Ads certification course',                     'MEDIUM', 'PENDING',  NULL, TIMESTAMP '2026-12-17 16:45:00');
