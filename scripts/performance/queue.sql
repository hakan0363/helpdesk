-- Run only in the disposable Compose environment, after the normal smoke test.
begin;
do $$
begin
    if (select count(*) from tickets) <> 15 then
        raise exception 'Expected a fresh Compose database with 15 demo tickets';
    end if;
end $$;

insert into tickets (id, requester_id, title, description, category, impact, urgency,
                     status, priority, created_at)
select gen_random_uuid(), 'queue-user-' || (n % 100), 'Network ticket ' || n,
       'Synthetic queue performance fixture', 'NETWORK', 'SINGLE_USER', 'HIGH',
       'OPEN', 'P3', current_timestamp - n * interval '1 second'
from generate_series(1, 9985) as n;
analyze tickets;
select status, count(*) from tickets group by status order by status;
commit;
