CREATE SEQUENCE feedback_reference_seq START WITH 1001 INCREMENT BY 1;

CREATE TABLE projects (
    id UUID PRIMARY KEY,
    workspace_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(4000),
    status VARCHAR(32) NOT NULL,
    created_by UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    version BIGINT NOT NULL,
    CONSTRAINT fk_projects_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces (id),
    CONSTRAINT fk_projects_created_by FOREIGN KEY (created_by) REFERENCES user_profiles (id)
);

CREATE INDEX idx_projects_workspace_id ON projects (workspace_id);

CREATE TABLE project_members (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    user_id UUID NOT NULL,
    role VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT uq_project_members_project_user UNIQUE (project_id, user_id),
    CONSTRAINT fk_project_members_project FOREIGN KEY (project_id) REFERENCES projects (id),
    CONSTRAINT fk_project_members_user FOREIGN KEY (user_id) REFERENCES user_profiles (id)
);

CREATE INDEX idx_project_members_user_id ON project_members (user_id);

CREATE TABLE invitations (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    email VARCHAR(320) NOT NULL,
    role VARCHAR(32) NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    invited_by UUID NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    accepted_at TIMESTAMP,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT uq_invitations_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_invitations_project FOREIGN KEY (project_id) REFERENCES projects (id),
    CONSTRAINT fk_invitations_invited_by FOREIGN KEY (invited_by) REFERENCES user_profiles (id)
);

CREATE INDEX idx_invitations_project_id ON invitations (project_id);

CREATE TABLE access_requests (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    requester_user_id UUID NOT NULL,
    message VARCHAR(2000),
    status VARCHAR(32) NOT NULL,
    resolved_by UUID,
    resolved_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_access_requests_project FOREIGN KEY (project_id) REFERENCES projects (id),
    CONSTRAINT fk_access_requests_requester FOREIGN KEY (requester_user_id) REFERENCES user_profiles (id),
    CONSTRAINT fk_access_requests_resolved_by FOREIGN KEY (resolved_by) REFERENCES user_profiles (id)
);

CREATE INDEX idx_access_requests_project_status ON access_requests (project_id, status);

CREATE TABLE repository_connections (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    provider VARCHAR(32) NOT NULL,
    external_repository_id VARCHAR(255),
    owner VARCHAR(255) NOT NULL,
    repository_name VARCHAR(255) NOT NULL,
    default_branch VARCHAR(255) NOT NULL,
    installation_reference VARCHAR(255),
    connection_status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    version BIGINT NOT NULL,
    CONSTRAINT uq_repository_connections_identity UNIQUE (project_id, provider, owner, repository_name),
    CONSTRAINT fk_repository_connections_project FOREIGN KEY (project_id) REFERENCES projects (id)
);

CREATE INDEX idx_repository_connections_project_id ON repository_connections (project_id);

CREATE TABLE feedback (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    submitted_by UUID NOT NULL,
    reference_code VARCHAR(32) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(20000) NOT NULL,
    feedback_type VARCHAR(32) NOT NULL,
    priority VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    version BIGINT NOT NULL,
    CONSTRAINT uq_feedback_reference_code UNIQUE (reference_code),
    CONSTRAINT fk_feedback_project FOREIGN KEY (project_id) REFERENCES projects (id),
    CONSTRAINT fk_feedback_submitted_by FOREIGN KEY (submitted_by) REFERENCES user_profiles (id)
);

CREATE INDEX idx_feedback_project_submitter ON feedback (project_id, submitted_by);

CREATE TABLE feedback_attachments (
    id UUID PRIMARY KEY,
    feedback_id UUID NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(255) NOT NULL,
    storage_key VARCHAR(1024) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_feedback_attachments_feedback FOREIGN KEY (feedback_id) REFERENCES feedback (id)
);

CREATE TABLE feedback_comments (
    id UUID PRIMARY KEY,
    feedback_id UUID NOT NULL,
    author_id UUID NOT NULL,
    body VARCHAR(8000) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_feedback_comments_feedback FOREIGN KEY (feedback_id) REFERENCES feedback (id),
    CONSTRAINT fk_feedback_comments_author FOREIGN KEY (author_id) REFERENCES user_profiles (id)
);

CREATE INDEX idx_feedback_comments_feedback_id ON feedback_comments (feedback_id);

CREATE TABLE feedback_ai_analysis (
    id UUID PRIMARY KEY,
    feedback_id UUID NOT NULL,
    category VARCHAR(64) NOT NULL,
    summary VARCHAR(8000) NOT NULL,
    suggested_priority VARCHAR(32) NOT NULL,
    duplicate_candidates VARCHAR(4000) NOT NULL,
    missing_information VARCHAR(4000) NOT NULL,
    clarification_questions VARCHAR(4000) NOT NULL,
    confidence DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_feedback_ai_analysis_feedback FOREIGN KEY (feedback_id) REFERENCES feedback (id)
);

CREATE TABLE background_jobs (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    resource_type VARCHAR(64) NOT NULL,
    resource_id UUID NOT NULL,
    initiated_by UUID NOT NULL,
    status VARCHAR(32) NOT NULL,
    error_message VARCHAR(2000),
    created_at TIMESTAMP NOT NULL,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    CONSTRAINT fk_background_jobs_project FOREIGN KEY (project_id) REFERENCES projects (id),
    CONSTRAINT fk_background_jobs_user FOREIGN KEY (initiated_by) REFERENCES user_profiles (id)
);

CREATE INDEX idx_background_jobs_resource ON background_jobs (resource_type, resource_id);

CREATE TABLE implementation_plans (
    id UUID PRIMARY KEY,
    feedback_id UUID NOT NULL,
    plan_version INTEGER NOT NULL,
    summary VARCHAR(8000) NOT NULL,
    technical_steps VARCHAR(20000) NOT NULL,
    affected_files VARCHAR(20000) NOT NULL,
    api_impact VARCHAR(8000) NOT NULL,
    database_impact VARCHAR(8000) NOT NULL,
    risks VARCHAR(8000) NOT NULL,
    testing_strategy VARCHAR(8000) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_by_ai BOOLEAN NOT NULL,
    approved_by UUID,
    approved_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    version BIGINT NOT NULL,
    CONSTRAINT uq_implementation_plans_version UNIQUE (feedback_id, plan_version),
    CONSTRAINT fk_implementation_plans_feedback FOREIGN KEY (feedback_id) REFERENCES feedback (id),
    CONSTRAINT fk_implementation_plans_approved_by FOREIGN KEY (approved_by) REFERENCES user_profiles (id)
);

CREATE INDEX idx_implementation_plans_feedback_id ON implementation_plans (feedback_id);

CREATE TABLE ai_executions (
    id UUID PRIMARY KEY,
    plan_id UUID NOT NULL,
    repository_id UUID NOT NULL,
    branch_name VARCHAR(255) NOT NULL,
    workspace_reference VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    version BIGINT NOT NULL,
    CONSTRAINT fk_ai_executions_plan FOREIGN KEY (plan_id) REFERENCES implementation_plans (id),
    CONSTRAINT fk_ai_executions_repository FOREIGN KEY (repository_id) REFERENCES repository_connections (id)
);

CREATE INDEX idx_ai_executions_plan_id ON ai_executions (plan_id);

CREATE TABLE execution_logs (
    id UUID PRIMARY KEY,
    execution_id UUID NOT NULL,
    level VARCHAR(16) NOT NULL,
    message VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_execution_logs_execution FOREIGN KEY (execution_id) REFERENCES ai_executions (id)
);

CREATE INDEX idx_execution_logs_execution_id ON execution_logs (execution_id, created_at);

CREATE TABLE execution_files (
    id UUID PRIMARY KEY,
    execution_id UUID NOT NULL,
    path VARCHAR(512) NOT NULL,
    base_content VARCHAR(100000) NOT NULL,
    content VARCHAR(100000) NOT NULL,
    developer_edited BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    version BIGINT NOT NULL,
    CONSTRAINT uq_execution_files_path UNIQUE (execution_id, path),
    CONSTRAINT fk_execution_files_execution FOREIGN KEY (execution_id) REFERENCES ai_executions (id)
);

CREATE TABLE pull_requests (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    repository_id UUID NOT NULL,
    execution_id UUID,
    feedback_id UUID,
    external_number INTEGER NOT NULL,
    title VARCHAR(255) NOT NULL,
    url VARCHAR(2048),
    head_branch VARCHAR(255) NOT NULL,
    base_branch VARCHAR(255) NOT NULL,
    state VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    version BIGINT NOT NULL,
    CONSTRAINT uq_pull_requests_external UNIQUE (repository_id, external_number),
    CONSTRAINT fk_pull_requests_project FOREIGN KEY (project_id) REFERENCES projects (id),
    CONSTRAINT fk_pull_requests_repository FOREIGN KEY (repository_id) REFERENCES repository_connections (id),
    CONSTRAINT fk_pull_requests_execution FOREIGN KEY (execution_id) REFERENCES ai_executions (id),
    CONSTRAINT fk_pull_requests_feedback FOREIGN KEY (feedback_id) REFERENCES feedback (id)
);

CREATE INDEX idx_pull_requests_project_id ON pull_requests (project_id);

CREATE TABLE code_review_findings (
    id UUID PRIMARY KEY,
    pull_request_id UUID NOT NULL,
    severity VARCHAR(32) NOT NULL,
    file_path VARCHAR(512) NOT NULL,
    line_number INTEGER,
    category VARCHAR(64) NOT NULL,
    description VARCHAR(4000) NOT NULL,
    suggestion VARCHAR(4000) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_code_review_findings_pull_request FOREIGN KEY (pull_request_id) REFERENCES pull_requests (id)
);

CREATE INDEX idx_code_review_findings_pull_request_id ON code_review_findings (pull_request_id);

CREATE TABLE deployments (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    repository_id UUID NOT NULL,
    commit_sha VARCHAR(64) NOT NULL,
    environment VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    provider VARCHAR(64) NOT NULL,
    external_deployment_id VARCHAR(255) NOT NULL,
    deployed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT uq_deployments_external UNIQUE (provider, external_deployment_id),
    CONSTRAINT fk_deployments_project FOREIGN KEY (project_id) REFERENCES projects (id),
    CONSTRAINT fk_deployments_repository FOREIGN KEY (repository_id) REFERENCES repository_connections (id)
);

CREATE INDEX idx_deployments_project_id ON deployments (project_id);

CREATE TABLE notifications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    project_id UUID,
    category VARCHAR(64) NOT NULL,
    title VARCHAR(255) NOT NULL,
    body VARCHAR(4000) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES user_profiles (id),
    CONSTRAINT fk_notifications_project FOREIGN KEY (project_id) REFERENCES projects (id)
);

CREATE INDEX idx_notifications_user_id ON notifications (user_id);

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY,
    actor_user_id UUID,
    workspace_id UUID,
    project_id UUID,
    action VARCHAR(64) NOT NULL,
    resource_type VARCHAR(64) NOT NULL,
    resource_id VARCHAR(64) NOT NULL,
    result VARCHAR(32) NOT NULL,
    metadata VARCHAR(2000),
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_audit_logs_project_id ON audit_logs (project_id, created_at);

CREATE TABLE webhook_events (
    id UUID PRIMARY KEY,
    provider VARCHAR(64) NOT NULL,
    delivery_id VARCHAR(255) NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    processed_at TIMESTAMP NOT NULL,
    CONSTRAINT uq_webhook_events_delivery UNIQUE (provider, delivery_id)
);
