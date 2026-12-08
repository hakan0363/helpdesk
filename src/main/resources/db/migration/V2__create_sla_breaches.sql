create table sla_breaches (
    ticket_id uuid not null references tickets (id),
    cycle_started_at timestamp with time zone not null,
    deadline_at timestamp with time zone not null,
    primary key (ticket_id, cycle_started_at)
);
