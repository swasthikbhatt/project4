-- Create a new database named project4
create database project4;

-- Create schemas for different entities and their audit history
create schema if not exists class_of_2025;
create schema if not exists parents_of_2025;
create schema if not exists parents_audit_history_schema;

-- Create a schema for sequences used in the project
create schema if not exists project4_sequences;

-- Create default schema for all entities that don't have a specific schema defined
create schema if not exists project4_schema;

-- Create default schema for all audit tables that don't have a specific schema defined
create schema project4_audit_history_schema;

-- Query all tables
select * from class_of_2025.students_info;
-- Address table
select * from project4_schema.student_address;
select * from parents_of_2025.parents_info;

-- Query all audit tables
select * from parents_audit_history_schema.parents_info_history_audit;
select * from project4_audit_history_schema.revinfo;

-- Query all sequences
select * from project4_sequences.student_sequence;
select * from project4_sequences.parent_sequence;