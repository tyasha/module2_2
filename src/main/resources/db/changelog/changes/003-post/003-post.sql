CREATE TABLE post
(
    id      BIGSERIAL PRIMARY KEY,
    writer_id BIGINT REFERENCES writer(id) ON DELETE RESTRICT,
    content text NOT NULL,
    created TIMESTAMP WITH TIME ZONE NOT NULL,
    updated TIMESTAMP WITH TIME ZONE,
    post_status varchar NOT NULL check ( post_status IN ('ACTIVE', 'UNDER_REVIEW', 'DELETED'))
);