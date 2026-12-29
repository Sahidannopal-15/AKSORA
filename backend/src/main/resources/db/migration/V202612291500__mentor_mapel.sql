CREATE TABLE mentor_mapel (
    mentor_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    mapel_id BIGINT NOT NULL REFERENCES mapel(id),
    PRIMARY KEY (mentor_id, mapel_id)
);
