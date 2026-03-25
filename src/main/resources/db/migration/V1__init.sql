CREATE TABLE IF NOT EXISTS companies (
     id uuid PRIMARY KEY,
     name varchar NOT NULL,
     plan_type integer NOT NULL DEFAULT 1,
     active boolean NOT NULL DEFAULT true,
     created_at timestamp NOT NULL DEFAULT now(),
    updated_at timestamp NOT NULL DEFAULT now(),
    deleted_at timestamp
);