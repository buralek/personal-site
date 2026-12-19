-- The projects the station map draws as facilities. GET /projects reads them,
-- and the owner writes them through PUT and DELETE on /projects/{project-id}.
--
-- Columns are named after the JSON properties they become: the snake_case
-- naming strategy and Hibernate's physical naming meet here, so no entity
-- field needs a @Column name.
--
-- The seed is only the initial content. After it, the owner changes projects
-- through the API, never through a new migration. Once merged to main, this
-- file never changes: a schema change is a new migration.
create table projects (
    -- Stable key, and the path segment the FE reaches the project at
    -- ("order-entry"). It is the {project-id} of /projects/{project-id}.
    url           text    primary key,
    -- The FE draws projects in payload order, and numbers them by position
    -- ("01", "02"), so no number is stored. Not unique: moving one project is
    -- one write, and two rows may share a value.
    sort_order    integer not null,
    -- Which structure the FE draws, by its catalog id. The backend does not
    -- know the FE's building catalog: the FE drops an unknown id and warns.
    building_id   text    not null,
    -- What kind of structure it is ("GEODESIC GLASS DOME · TYPE-H").
    facility_type text    not null,
    -- The map tag's short name.
    short_label   text    not null,
    name          text    not null,
    -- How far along the project is. The FE prints a legend of every value.
    state         text    not null
                  check (state in ('LIVE', 'SHIPPING', 'EXPERIMENT', 'ARCHIVED')),
    summary       text    not null,
    -- First year of work.
    year_from     integer not null,
    -- Last year of work, or null while the project still runs.
    year_to       integer,
    -- The company it was built at.
    company       text    not null,
    -- The role held there.
    position      text    not null,
    -- The technologies used, in display order.
    stack         text[]  not null,
    check (year_to is null or year_to >= year_from),
    -- An archived project has ended, so it has an end year.
    check (state <> 'ARCHIVED' or year_to is not null)
);

-- Public values only: this file is committed.
insert into projects (url, sort_order, building_id, facility_type, short_label, name, state, summary, year_from, year_to, company, position, stack) values
    ('mobile-ss7-protocol', 1, 'signal-relay-tower', 'SIGNAL RELAY TOWER · TYPE-T', 'SS7 RELAY TOWER', 'Mobile SS7 Protocol', 'LIVE',
     'Signaling backbone for mobile operators — SS7 stacks routing call setup and SMS across the core network.',
     2013, 2015, 'Mera NN (Orion Innovation)', 'Java Engineer',
     array['Java', 'SS7', 'SCTP', 'Unix']),
    ('order-entry', 2, 'order-entry-needle', 'ORDER-ENTRY SPIRE · TYPE-O', 'ORDER ENTRY SPIRE', 'Order Entry · Mobile Operators', 'LIVE',
     'Order intake and provisioning for mobile operators — a deck control floor capturing, validating, and dispatching new service requests into the core.',
     2015, 2020, 'Netcracker', 'Senior Java Engineer',
     array['Java', 'Spring', 'Hibernate', 'REST API', 'PostgreSQL', 'MongoDB', 'Kubernetes', 'Redis', 'RabbitMQ']),
    ('bank-cards-delivery', 3, 'cards-vault-garage', 'ARMORED VAULT GARAGE · TYPE-V', 'CARDS VAULT', 'Bank Cards Delivery Mgmt', 'ARCHIVED',
     'Issuance and delivery management for bank cards — from personalization through secure courier logistics to the customer.',
     2020, 2021, 'Andersen Lab', 'Lead Java Engineer',
     array['Java', 'Spring', 'Hibernate', 'Kafka', 'Docker', 'PostgreSQL']),
    ('grocery-warehouse-automation', 4, 'warehouse', 'ROBOTIC PICK HOUSE · TYPE-W', 'AUTOMATION WAREHOUSE', 'Automated Grocery Warehouse', 'LIVE',
     'Robotics and conveyor control for an automated grocery warehouse.',
     2021, 2024, 'Picnic', 'Senior Full-stack Engineer',
     array['Java', 'Spring', 'Angular', 'PostgreSQL', 'jOOQ', 'RabbitMQ', 'Python', 'AWS', 'Selenium', 'Cucumber']),
    ('energy-management', 5, 'energy-management-system', 'ENERGY PLAZA · TYPE-E', 'ENERGY SYSTEM', 'Energy Management', 'LIVE',
     'Energy management across storage, solar, and charging — balancing a BESS / PV / EV in real time.',
     2024, 2026, 'Ampowr', 'Senior/Lead Java Engineer',
     array['Java', 'Spring', 'TimescaleDB', 'RabbitMQ', 'Redis', 'Google Cloud', 'Grafana', 'Testcontainers', 'Modbus']),
    ('seabed-survey', 6, 'geodesic-survey-vessel', 'SURVEY VESSEL · TYPE-G', 'SURVEY VESSEL', 'Geotechnical Seabed Survey', 'LIVE',
     'Topaz — sample and sample test management on board a geotechnical research vessel.',
     2026, null, 'Fugro', 'Senior Full-stack Engineer',
     array['Java', 'Claude Code', 'Spring', 'Hibernate', 'MSSQL', 'AWS', 'Kubernetes', 'Rancher', 'Kafka']),
    ('personal-site', 7, 'main-glass-dome', 'GEODESIC GLASS DOME · TYPE-H', 'PERSONAL SITE STATION', 'Haarlem Station · Personal Site', 'SHIPPING',
     'My personal site — a hand-built portfolio in the Atomic Age style, where every past project is a building on the map.',
     2026, null, 'Personal', 'Senior Software Engineer',
     array['Java', 'Angular', 'Claude Code', 'Kubernetes', 'Helm', 'Hibernate', 'PostgreSQL', 'Grafana', 'Kafka']);
