CREATE DATABASE IF NOT EXISTS kdt_museum CHARACTER SET utf8mb4;
USE kdt_museum;

-- 전시가 참조하는 전시실을 먼저 만든다.
CREATE TABLE IF NOT EXISTS museum_hall (
                                           id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                           code VARCHAR(16) NOT NULL UNIQUE,
    display_name VARCHAR(40) NOT NULL
    ) DEFAULT CHARACTER SET utf8mb4;

CREATE TABLE IF NOT EXISTS museum_exhibit (
                                              id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                              hall_id BIGINT NOT NULL,
                                              name VARCHAR(40) NOT NULL,
    description VARCHAR(160) NOT NULL,
    CONSTRAINT fk_museum_exhibit_hall FOREIGN KEY (hall_id) REFERENCES museum_hall(id)
    ) DEFAULT CHARACTER SET utf8mb4;

-- 콘솔에서 다시 실행할 때 이미 있는 코드는 삽입하지 않는다.
INSERT INTO museum_hall (code, display_name)
SELECT 'ANNEX', '별관 전시실'
    WHERE NOT EXISTS (SELECT 1 FROM museum_hall WHERE code = 'ANNEX');

INSERT INTO museum_hall (code, display_name)
SELECT 'MAIN', '본관 전시실'
    WHERE NOT EXISTS (SELECT 1 FROM museum_hall WHERE code = 'MAIN');