package com.coderobo.delivery.editor.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.common.web.PageRequests;
import com.coderobo.delivery.editor.dto.EditorDtos.Content;
import com.coderobo.delivery.editor.dto.EditorDtos.Diff;
import com.coderobo.delivery.editor.dto.EditorDtos.Entry;
import com.coderobo.delivery.editor.dto.EditorDtos.SaveRequest;
import com.coderobo.delivery.editor.entity.ExecutionFile;
import com.coderobo.delivery.editor.repository.ExecutionFileRepository;
import com.coderobo.delivery.execution.entity.AiExecution;
import com.coderobo.delivery.execution.service.ExecutionService;
import com.coderobo.delivery.feedback.service.FeedbackService;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.delivery.planning.service.PlanningService;
import com.coderobo.account.project.service.ProjectService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EditorService {

	private final ExecutionFileRepository files;
	private final ExecutionService executions;
	private final PlanningService plans;
	private final FeedbackService feedbackItems;
	private final ProjectService projects;
	private final MembershipService memberships;
	private final AuditService audit;

	public EditorService(ExecutionFileRepository files, ExecutionService executions, PlanningService plans,
			FeedbackService feedbackItems, ProjectService projects, MembershipService memberships, AuditService audit) {
		this.files = files;
		this.executions = executions;
		this.plans = plans;
		this.feedbackItems = feedbackItems;
		this.projects = projects;
		this.memberships = memberships;
		this.audit = audit;
	}

	@Transactional(readOnly = true)
	public Page<Entry> list(UUID executionId, int page, int size) {
		executions.requireStaffExecution(executionId);
		return files.findByExecutionId(executionId, PageRequests.of(page, size, Sort.by(Sort.Direction.ASC, "path")))
				.map(Entry::from);
	}

	@Transactional(readOnly = true)
	public Content content(UUID executionId, String path) {
		executions.requireStaffExecution(executionId);
		return Content.from(requireFile(executionId, normalize(path)));
	}

	@Transactional
	public Content save(UUID executionId, SaveRequest request) {
		AiExecution execution = executions.requireStaffExecution(executionId);
		String path = normalize(request.path());
		ExecutionFile file = files.findByExecutionIdAndPath(executionId, path)
				.orElseGet(() -> ExecutionFile.developer(executionId, path, request.content()));
		if (file.getPath() != null && files.findByExecutionIdAndPath(executionId, path).isPresent()) {
			file.saveDeveloperContent(request.content());
		}
		ExecutionFile saved = files.save(file);
		var plan = plans.load(execution.getPlanId());
		var feedback = feedbackItems.require(plan.getFeedbackId());
		var project = projects.requireExisting(feedback.getProjectId());
		audit.record(memberships.currentProfile().getId(), project.getWorkspaceId(), project.getId(), "DEVELOPER_EDIT",
				"EXECUTION_FILE", executionId, "SUCCESS", path);
		return Content.from(saved);
	}

	@Transactional(readOnly = true)
	public List<Diff> diff(UUID executionId, String path) {
		executions.requireStaffExecution(executionId);
		List<ExecutionFile> selected;
		if (path == null || path.isBlank()) {
			selected = files.findByExecutionIdOrderByPathAsc(executionId);
		}
		else {
			selected = List.of(requireFile(executionId, normalize(path)));
		}
		List<Diff> diffs = new ArrayList<>();
		for (ExecutionFile file : selected) {
			diffs.add(new Diff(file.getPath(), unified(file.getPath(), file.getBaseContent(), file.getContent()),
					file.isDeveloperEdited()));
		}
		return diffs;
	}

	@Transactional
	public Content writeFromAgent(UUID executionId, String path, String content, boolean overwriteDeveloperEdits) {
		String safePath = normalize(path);
		ExecutionFile existing = files.findByExecutionIdAndPath(executionId, safePath).orElse(null);
		if (existing != null && existing.isDeveloperEdited() && !overwriteDeveloperEdits) {
			throw new ApiException(HttpStatus.CONFLICT, "DEVELOPER_EDIT_PROTECTED",
					"A developer edit cannot be overwritten without explicit approval.");
		}
		if (existing == null) {
			return Content.from(files.save(ExecutionFile.generated(executionId, safePath, content)));
		}
		if (overwriteDeveloperEdits || !existing.isDeveloperEdited()) {
			existing.overwriteApproved(content);
		}
		return Content.from(existing);
	}

	private ExecutionFile requireFile(UUID executionId, String path) {
		return files.findByExecutionIdAndPath(executionId, path)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "FILE_NOT_FOUND", "File not found in this execution."));
	}

	static String normalize(String path) {
		if (path == null || path.isBlank() || path.length() > 512 || path.startsWith("/") || path.startsWith("\\")
				|| path.contains("..") || path.contains("\\") || path.contains("\0")) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "path: must stay inside the execution workspace.");
		}
		return path.trim();
	}

	private static String unified(String path, String base, String current) {
		if (base.equals(current)) {
			return "";
		}
		return "--- a/" + path + "\n+++ b/" + path + "\n" + prefix("-", base) + prefix("+", current);
	}

	private static String prefix(String marker, String value) {
		if (value.isEmpty()) {
			return "";
		}
		StringBuilder builder = new StringBuilder();
		for (String line : value.split("\n", -1)) {
			builder.append(marker).append(line).append('\n');
		}
		return builder.toString();
	}

}
