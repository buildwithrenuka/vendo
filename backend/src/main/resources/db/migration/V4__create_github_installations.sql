CREATE TABLE IF NOT EXISTS github_installations (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    installation_id BIGINT NOT NULL,
    account_login VARCHAR(255) NOT NULL,
    account_type VARCHAR(32) NOT NULL,
    installed_by UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT uq_github_installations_project_installation UNIQUE (project_id, installation_id),
    CONSTRAINT fk_github_installations_project FOREIGN KEY (project_id) REFERENCES projects (id)
);

CREATE INDEX IF NOT EXISTS idx_github_installations_project_id ON github_installations (project_id);
