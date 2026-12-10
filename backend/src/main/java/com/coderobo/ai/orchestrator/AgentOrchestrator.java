package com.coderobo.ai.orchestrator;

import com.coderobo.ai.job.BackgroundJob;
import com.coderobo.ai.job.JobService;
import com.coderobo.delivery.triage.service.TriageAgent;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class AgentOrchestrator {

	private final JobService jobs;
	private final TriageAgent triage;

	public AgentOrchestrator(JobService jobs, TriageAgent triage) {
		this.jobs = jobs;
		this.triage = triage;
	}

	@Async("agentExecutor")
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onJob(AgentJobRequested event) {
		BackgroundJob job = jobs.require(event.jobId());
		if ("TRIAGE".equals(job.getResourceType())) {
			triage.run(event.jobId());
		}
	}

}
