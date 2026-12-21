create table ticket_history (
    id bigint generated always as identity primary key,
    ticket_id uuid not null references tickets(id),
    change_type varchar(32) not null check (change_type in ('STATUS', 'ASSIGNMENT', 'PRIORITY', 'CATEGORY')),
    old_value text,
    new_value text,
    actor_id text,
    actor_role varchar(32),
    changed_at timestamp with time zone not null,
    reason text,
    check ((actor_id is null) = (actor_role is null)),
    check (change_type not in ('PRIORITY', 'CATEGORY') or (reason is not null and length(trim(reason)) > 0))
);

create index ticket_history_by_ticket on ticket_history(ticket_id, id);
