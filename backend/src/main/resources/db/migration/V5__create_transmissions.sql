-- One row per message a visitor sent through POST /transmissions. The sending
-- limits count these rows, and the owner reads them for statistics. A message
-- refused by a limit gets no row, so a script cannot fill the table.
--
-- No seed: the table starts empty. The message body is never stored, because
-- the owner's mailbox holds it. Once merged to main, this file never changes:
-- a schema change is a new migration.
create table transmissions (
    -- Assigned by the backend, so a second save updates the row's status.
    id         uuid        primary key,
    -- When the message arrived.
    created_at timestamptz not null,
    -- PENDING before the e-mail leaves, then SENT or FAILED. SPAM was never sent.
    status     text        not null
                           check (status in ('PENDING', 'SENT', 'FAILED', 'SPAM')),
    -- The visitor's e-mail address as typed. Nobody has verified it.
    reply_to   text        not null,
    subject    text        not null
);

-- For the limit on the whole site: every row of the last hour.
create index transmissions_created_at_idx on transmissions (created_at);

-- For the limits per sender. An address is one sender in any case, so the
-- queries compare lower(reply_to), and only an index on that expression helps.
create index transmissions_sender_idx on transmissions (lower(reply_to));
