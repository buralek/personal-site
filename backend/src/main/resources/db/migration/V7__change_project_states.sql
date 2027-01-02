-- A project's state now says how much of the project exists on this website.
-- ON_RECONSTRUCTION is new. EXPERIMENT and ARCHIVED are gone.
--
-- V3 names no check, so Postgres generated these two names:
--   projects_state_check  the list of allowed states
--   projects_check1       an ARCHIVED project needs an end year
-- projects_check stays: it keeps year_to from being before year_from.
alter table projects drop constraint projects_state_check;
alter table projects drop constraint projects_check1;

-- This runs before the new check, which rejects a row that holds a removed
-- state. Only the personal site itself exists on the website so far.
update projects
set state = case url when 'personal-site' then 'LIVE' else 'ON_RECONSTRUCTION' end;

alter table projects add constraint projects_state_check
    check (state in ('LIVE', 'SHIPPING', 'ON_RECONSTRUCTION'));
