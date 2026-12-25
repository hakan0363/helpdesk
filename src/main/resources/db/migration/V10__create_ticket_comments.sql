create table ticket_comments (
    id bigint generated always as identity primary key,
    ticket_id uuid not null references tickets (id),
    author_id text not null,
    author_role varchar(32) not null,
    text varchar(1000) not null,
    created_at timestamp with time zone not null
);

create index ticket_comments_by_ticket on ticket_comments (ticket_id, id);
