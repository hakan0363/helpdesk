create table technicians (
    id varchar(255) primary key
);

create table technician_categories (
    technician_id varchar(255) not null references technicians (id),
    category varchar(32) not null,
    primary key (technician_id, category)
);

alter table tickets add column assignee_id varchar(255) references technicians (id);
