-- Invented data, loaded only with the "demo" profile.
INSERT IGNORE INTO category (id, name, description) VALUES
    (1, 'Design', 'Logos, interfaces and print'),
    (2, 'Development', 'Websites and small applications');
INSERT IGNORE INTO service_offer (id, category_id, title, description, price, duration_days) VALUES
    (1, 1, 'Logo and colour palette', 'Three proposals, two rounds of changes.', 180.00, 5),
    (2, 2, 'Landing page', 'One responsive page with a contact form.', 450.00, 10),
    (3, 2, 'Fix a Spring Boot bug', 'One defect, with a test that shows it.', 90.00, 2);
INSERT IGNORE INTO member (id, name, email, subscription_type, subscription_expires_on) VALUES
    (1, 'Amira Demo', 'amira@example.com', 'ANNUAL', '2027-12-31'),
    (2, 'Karim Demo', 'karim@example.com', NULL, NULL);
INSERT IGNORE INTO orders (id, member_id, service_id, status, price, ordered_on) VALUES
    (1, 1, 1, 'COMPLETED', 180.00, '2026-11-02'),
    (2, 2, 2, 'ACCEPTED', 450.00, '2026-12-10'),
    (3, 1, 3, 'PENDING', 90.00, '2026-12-20');
INSERT IGNORE INTO review (id, order_id, rating, comment, reviewed_on) VALUES
    (1, 1, 5, 'Clear proposals and delivered early.', '2026-11-09');
INSERT IGNORE INTO complaint (id, member_id, order_id, subject, description, status, opened_on) VALUES
    (1, 2, 2, 'No update yet', 'The order was accepted two weeks ago.', 'OPEN', '2026-12-24');
