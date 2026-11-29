-- SwiftDispatch Logistics - Multi-Service PostgreSQL Database Initialization
-- Idempotent creation of additional databases (swift_auth_db is created by POSTGRES_DB)

SELECT 'CREATE DATABASE swift_auth_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'swift_auth_db')\gexec

SELECT 'CREATE DATABASE swift_shipment_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'swift_shipment_db')\gexec

SELECT 'CREATE DATABASE swift_tracking_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'swift_tracking_db')\gexec

SELECT 'CREATE DATABASE swift_notification_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'swift_notification_db')\gexec
