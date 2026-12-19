-- The static readings of the station's one control panel. GET /control-panels
-- reads them beside the live readings from GitHub, and the owner replaces them
-- through PUT /control-panels/availability and PUT /control-panels/stack.
--
-- The panel's JSON nests, and a column cannot. So each column joins its JSON
-- path with "_": availability.level is availability_level. The entity mapper
-- rebuilds the nesting.
--
-- The seed is only the initial content. After it, the owner changes the panel
-- through the API, never through a new migration. Once merged to main, this
-- file never changes: a schema change is a new migration.
create table control_panels (
    -- The check allows one row only: the station has one control panel.
    id                   smallint primary key check (id = 1),
    -- The gauge's zone.
    availability_level   text     not null check (availability_level in ('OPEN', 'SOON', 'BUSY')),
    -- The needle's position along the arc.
    availability_percent integer  not null check (availability_percent between 0 and 100)
);

-- The stack equalizer's bars. A PUT replaces every row at once, and the
-- backend numbers sort_order 1, 2, 3 from the request's list order.
create table stack_channels (
    -- Display position, first bar first. Also the key: the FE has no channel id.
    sort_order integer primary key,
    -- The technology ("Java"). Unique, so the equalizer never shows a bar twice.
    label      text    not null unique,
    -- Self-rated proficiency, as the bar's height.
    level      integer not null check (level between 0 and 100)
);

insert into control_panels (id, availability_level, availability_percent)
values (1, 'BUSY', 80);

insert into stack_channels (sort_order, label, level) values
    (1, 'AI engineering', 70),
    (2, 'Java',           100),
    (3, 'Spring',         80),
    (4, 'Angular',        60),
    (5, 'Database',       70),
    (6, 'Message broker', 80),
    (7, 'Kubernetes',     60),
    (8, 'Tech Design',    80);
