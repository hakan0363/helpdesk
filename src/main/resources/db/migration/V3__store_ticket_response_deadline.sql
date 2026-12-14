alter table tickets add column response_cycle_started_at timestamp with time zone;
alter table tickets add column response_deadline_at timestamp with time zone;
alter table tickets add column response_recorded boolean;

alter table tickets add constraint ticket_response_cycle_complete check (
    (response_cycle_started_at is null and response_deadline_at is null and response_recorded is null)
    or (response_cycle_started_at is not null and response_deadline_at is not null and response_recorded is not null)
);
