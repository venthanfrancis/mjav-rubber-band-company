CREATE DATABASE IF NOT EXISTS mjav_rubber_band_company;

CREATE USER IF NOT EXISTS 'mjav_app'@'localhost'
IDENTIFIED BY 'Mjav@12345';

GRANT ALL PRIVILEGES
ON mjav_rubber_band_company.*
TO 'mjav_app'@'localhost';

FLUSH PRIVILEGES;
