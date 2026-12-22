create table ticket_escalations (
    ticket_id uuid not null references tickets (id),
    cycle_started_at timestamp with time zone not null,
    deadline_at timestamp with time zone not null,
    priority varchar(2) not null check (priority in ('P1', 'P2')),
    primary key (ticket_id, cycle_started_at)
);
