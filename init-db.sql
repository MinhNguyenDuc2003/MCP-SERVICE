-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Create application schema
CREATE SCHEMA IF NOT EXISTS mcp_project;

-- Enable uuid generation
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
