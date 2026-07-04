CREATE TABLE post_label
(
    label_id BIGINT REFERENCES label(id) ON DELETE CASCADE,
    post_id BIGINT REFERENCES post(id) ON DELETE CASCADE,
    PRIMARY KEY (label_id,post_id)
);
