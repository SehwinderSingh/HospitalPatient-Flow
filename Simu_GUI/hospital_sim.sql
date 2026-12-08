-- Database for the hospital simulator.
-- Running this file again deletes all saved runs and starts with an empty table.

DROP DATABASE IF EXISTS hospital_sim;
CREATE DATABASE hospital_sim;
USE hospital_sim;

-- One row = one simulation run (what the user typed in + the results)
CREATE TABLE simulation_run (
    id INT NOT NULL AUTO_INCREMENT,
    run_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    simulation_time DOUBLE NOT NULL,
    arrival_interval DOUBLE NOT NULL,
    emergency_percentage DOUBLE NOT NULL,
    total_arrivals INT NOT NULL,
    emergency_patients INT NOT NULL,
    non_emergency_patients INT NOT NULL,
    completed_patients INT NOT NULL,
    patients_in_hospital INT NOT NULL,
    average_time DOUBLE NOT NULL,
    registration_utilization DOUBLE NOT NULL,
    triage_utilization DOUBLE NOT NULL,
    emergency_utilization DOUBLE NOT NULL,
    non_emergency_utilization DOUBLE NOT NULL,
    ambulance_percentage DOUBLE NOT NULL DEFAULT 0,
    direct_patients INT NOT NULL DEFAULT 0,
    lab_utilization DOUBLE NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- The user our Java program logs in with
DROP USER IF EXISTS 'appuser'@'localhost';
CREATE USER 'appuser'@'localhost' IDENTIFIED BY 'password';
GRANT SELECT, INSERT, UPDATE, DELETE ON hospital_sim.* TO 'appuser'@'localhost';
