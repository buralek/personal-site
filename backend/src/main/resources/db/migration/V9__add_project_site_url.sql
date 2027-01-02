-- Where a project lives when it lives outside this website. The FE's button
-- into the project opens this address.
--
-- Null for a project this website shows itself: the FE then opens its own page
-- for the project, at /projects/{project-id}.
alter table projects add column site_url text;

-- Only the initial content. After this, the owner changes it through the API.
-- A reader is already on the personal site, so its button opens the source code.
update projects set site_url = 'https://github.com/buralek/personal-site' where url = 'personal-site';
