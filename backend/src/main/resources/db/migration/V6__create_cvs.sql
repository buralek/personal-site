-- The owner's CV, a PDF file. GET /cvs serves it, and the owner writes it
-- through PUT and DELETE on /cvs.
--
-- No seed: the repository is public, and the owner uploads the file through
-- the API. Until then the table is empty and GET /cvs answers 404.
--
-- Once merged to main, this file never changes: a schema change is a new
-- migration.
create table cvs (
    -- The check allows one row only: the station serves one CV.
    id      smallint primary key check (id = 1),
    -- The file, byte for byte. The backend limits its size before storing it.
    content bytea    not null
);
