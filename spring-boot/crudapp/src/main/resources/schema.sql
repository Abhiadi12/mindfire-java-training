CREATE TABLE room (
                      id     INT PRIMARY KEY,
                      type   VARCHAR(20) NOT NULL CHECK (type IN ('NORMAL', 'DELUXE', 'SUITE')),
                      price  INT NOT NULL,
                      status VARCHAR(10) NOT NULL CHECK (status IN ('FREE', 'BOOKED'))
);

CREATE TABLE booking (
                         id      INT AUTO_INCREMENT PRIMARY KEY,
                         room_id INT NOT NULL,
                         guest   VARCHAR(50) NOT NULL
);