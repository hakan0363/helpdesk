alter table tickets add column creator_id text;
alter table tickets add column creator_role varchar(32);
update tickets set creator_id = requester_id, creator_role = 'REQUESTER';