-- ============================================================
-- Sample seed data for local testing / demo screenshots
-- Run AFTER schema.sql
-- Password for all demo users is: Password123
-- (hash below is SHA-256 of "Password123" - see PasswordUtil.java)
-- ============================================================

USE devtask_platform;

INSERT INTO users (username, email, password_hash, full_name) VALUES
('alice',   'alice@example.com',   'jttUW1IMnGSi1jgZvWbPOQ==:VwZMZJSWi4rm06dDnSwazIuaPvHj6zhYiiWxj2hY4lI=', 'Alice Johnson'),
('bob',     'bob@example.com',     '7lhn0CHsWr8sm9MRoeAMdQ==:AoAtjjaqBaE0TOj+1WjrWmqCOFyjV8QEeoRRYWAoCpY=', 'Bob Smith'),
('charlie', 'charlie@example.com', 'qYEtf9rWScxfRPwGA5VvYA==:8CVcuUuoG2fiyvjZpNeygl9jsNuKWPSywOltEeZbMqI=', 'Charlie Lee');

INSERT INTO projects (name, description, owner_id) VALUES
('Inventory System', 'Internal inventory tracking tool', 1),
('Marketing Website', 'Public marketing site redesign', 2);

INSERT INTO project_members (project_id, user_id) VALUES
(1, 1), (1, 2),
(2, 2), (2, 3);

INSERT INTO tasks (project_id, title, description, status, created_by, assigned_to) VALUES
(1, 'Design DB schema', 'Create ER diagram and SQL schema', 'COMPLETED', 1, 1),
(1, 'Build REST endpoints', 'Implement CRUD endpoints for items', 'IN_PROGRESS', 1, 2),
(2, 'Landing page redesign', 'Refresh hero section copy and layout', 'TO_DO', 2, 3);

INSERT INTO assignments (task_id, user_id, assigned_by) VALUES
(1, 1, 1),
(2, 2, 1),
(3, 3, 2);

INSERT INTO activity_logs (task_id, project_id, user_id, action_type, message) VALUES
(1, 1, 1, 'TASK_CREATED', 'Task "Design DB schema" created by alice'),
(1, 1, 1, 'STATUS_CHANGED', 'Task "Design DB schema" moved from IN_PROGRESS to COMPLETED'),
(2, 1, 1, 'TASK_CREATED', 'Task "Build REST endpoints" created by alice'),
(2, 1, 1, 'ASSIGNMENT_UPDATED', 'Task "Build REST endpoints" assigned to bob'),
(3, 2, 2, 'TASK_CREATED', 'Task "Landing page redesign" created by bob'),
(3, 2, 2, 'ASSIGNMENT_UPDATED', 'Task "Landing page redesign" assigned to charlie');
