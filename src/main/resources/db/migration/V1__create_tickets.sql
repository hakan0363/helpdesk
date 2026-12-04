create table tickets (
    id uuid primary key,
    requester_id text not null,
    title text not null,
    description text not null,
    category varchar(32) not null,
    impact varchar(32) not null,
    urgency varchar(32) not null,
    location text,
    phone text,
    status varchar(32) not null,
    priority varchar(32) not null,
    created_at timestamp with time zone not null
);
