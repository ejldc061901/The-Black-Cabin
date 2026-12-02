CREATE EXTENSION IF NOT EXISTS btree_gist;

ALTER TABLE bookings
    ADD COLUMN stay daterange GENERATED ALWAYS AS (daterange(check_in, check_out, '[)')) STORED;

ALTER TABLE bookings
    ADD CONSTRAINT no_overlapping_confirmed
    EXCLUDE USING gist (stay WITH &&) WHERE (status = 'CONFIRMED');
