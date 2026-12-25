-- Synthetic demo technicians and tickets for the Docker Compose environment. No real people or data.
-- Loaded only when Flyway also scans classpath:db/seed (set in compose.yaml), never in the default build.
-- Repeatable migration: Flyway runs it again when this file changes; ON CONFLICT keeps it safe to rerun.
-- Priorities follow the impact x urgency matrix (SR-03); Hardware and Printer tickets have a location (SR-01).
-- Creation times are relative to the first load, so some tickets are already past their response deadline.
-- Technicians come before the assigned tickets, because tickets.assignee_id references them.

insert into technicians (id) values
('demo-technician-01'),
('demo-technician-02'),
('demo-technician-03'),
('demo-technician-04'),
('demo-technician-05')
on conflict do nothing;

insert into technician_categories (technician_id, category) values
('demo-technician-01', 'NETWORK'),
('demo-technician-02', 'ACCOUNT'),
('demo-technician-03', 'HARDWARE'),
('demo-technician-03', 'PRINTER'),
('demo-technician-04', 'SOFTWARE'),
('demo-technician-05', 'OTHER')
on conflict do nothing;

insert into tickets (id, requester_id, title, description, category, impact, urgency, location, phone, status, priority, created_at) values
('d0000000-0000-4000-8000-000000000001', 'demo-requester-01', 'Office network down on floor 2', 'No wired or wireless connection for the whole floor.', 'NETWORK', 'MANY_USERS', 'HIGH', null, '555-0101', 'OPEN', 'P1', current_timestamp - interval '30' minute),
('d0000000-0000-4000-8000-000000000002', 'demo-requester-02', 'VPN drops for the finance team', 'The VPN disconnects every few minutes for the finance team.', 'NETWORK', 'GROUP', 'HIGH', null, '555-0102', 'OPEN', 'P2', current_timestamp - interval '3' hour),
('d0000000-0000-4000-8000-000000000003', 'demo-requester-03', 'Password reset needed', 'Locked out after too many login attempts.', 'ACCOUNT', 'SINGLE_USER', 'HIGH', null, '555-0103', 'OPEN', 'P3', current_timestamp - interval '2' hour),
('d0000000-0000-4000-8000-000000000004', 'demo-requester-04', 'Change display name', 'Please update my display name in the directory.', 'ACCOUNT', 'SINGLE_USER', 'LOW', null, '555-0104', 'OPEN', 'P4', current_timestamp - interval '26' hour),
('d0000000-0000-4000-8000-000000000005', 'demo-requester-05', 'Laptop battery does not charge', 'The battery stays at 0 percent when plugged in.', 'HARDWARE', 'SINGLE_USER', 'MEDIUM', 'Building A, Room 204', '555-0105', 'OPEN', 'P4', current_timestamp - interval '50' hour),
('d0000000-0000-4000-8000-000000000006', 'demo-requester-06', 'Meeting room screen not working', 'The wall screen shows no signal from any laptop.', 'HARDWARE', 'GROUP', 'MEDIUM', 'Building B, Meeting Room 1', '555-0106', 'OPEN', 'P3', current_timestamp - interval '5' hour),
('d0000000-0000-4000-8000-000000000007', 'demo-requester-01', 'Email client crashes after update', 'The email client closes right after it starts.', 'SOFTWARE', 'MANY_USERS', 'MEDIUM', null, '555-0101', 'OPEN', 'P2', current_timestamp - interval '7' hour),
('d0000000-0000-4000-8000-000000000008', 'demo-requester-07', 'Cannot open project files', 'The editor shows an error when opening project files.', 'SOFTWARE', 'SINGLE_USER', 'HIGH', null, '555-0107', 'OPEN', 'P3', current_timestamp - interval '1' hour),
('d0000000-0000-4000-8000-000000000009', 'demo-requester-08', 'Printer prints blank pages', 'Every print job comes out as blank pages.', 'PRINTER', 'GROUP', 'LOW', 'Building A, Floor 3', '555-0108', 'OPEN', 'P3', current_timestamp - interval '30' hour),
('d0000000-0000-4000-8000-000000000010', 'demo-requester-02', 'Main printer queue stuck', 'Jobs stay in the queue and nothing prints.', 'PRINTER', 'MANY_USERS', 'LOW', 'Building C, Print Room', '555-0102', 'OPEN', 'P3', current_timestamp - interval '4' hour),
('d0000000-0000-4000-8000-000000000011', 'demo-requester-09', 'Request a new shared folder', 'The project team needs a shared folder.', 'OTHER', 'GROUP', 'MEDIUM', null, '555-0109', 'OPEN', 'P3', current_timestamp - interval '10' hour),
('d0000000-0000-4000-8000-000000000012', 'demo-requester-10', 'Question about software licence', 'Is the design tool licence valid for home use?', 'OTHER', 'SINGLE_USER', 'MEDIUM', null, '555-0110', 'OPEN', 'P4', current_timestamp - interval '80' hour)
on conflict do nothing;

-- Assigned tickets that nobody has started yet.
insert into tickets (id, requester_id, title, description, category, impact, urgency, location, phone, status, priority, created_at, assignee_id) values
('d0000000-0000-4000-8000-000000000013', 'demo-requester-03', 'Slow Wi-Fi in the library', 'Pages take very long to load in the reading area.', 'NETWORK', 'GROUP', 'MEDIUM', null, '555-0103', 'ASSIGNED', 'P3', current_timestamp - interval '6' hour, 'demo-technician-01'),
('d0000000-0000-4000-8000-000000000014', 'demo-requester-05', 'Printer asks for a new toner', 'The office printer shows a low toner warning.', 'PRINTER', 'SINGLE_USER', 'MEDIUM', 'Building A, Room 204', '555-0105', 'ASSIGNED', 'P4', current_timestamp - interval '20' hour, 'demo-technician-03')
on conflict do nothing;

-- A ticket in progress has its response recorded, so it never counts as a missed response deadline (P2: 6 hours).
insert into tickets (id, requester_id, title, description, category, impact, urgency, location, phone, status, priority, created_at, assignee_id, response_cycle_started_at, response_deadline_at, response_recorded) values
('d0000000-0000-4000-8000-000000000015', 'demo-requester-08', 'Course registration page shows an error', 'Many students see an error after they log in.', 'SOFTWARE', 'MANY_USERS', 'MEDIUM', null, '555-0108', 'IN_PROGRESS', 'P2', current_timestamp - interval '2' hour, 'demo-technician-04', current_timestamp - interval '2' hour, current_timestamp + interval '4' hour, true)
on conflict do nothing;
update tickets set creator_id = requester_id, creator_role = 'REQUESTER' where creator_id is null;