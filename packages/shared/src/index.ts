export type UserRole = "undecided" | "buyer" | "supplier";

export type BuyerVerificationStatus =
  | "none"
  | "pending"
  | "approved"
  | "rejected";

export type SubmissionStatus =
  | "draft"
  | "submitted"
  | "auto_approved"
  | "pending_review"
  | "approved"
  | "rejected";

export type PricingTier = "standard" | "enterprise";

export type FeatureRequestType = "feature" | "bug";

export type FeatureRequestStatus =
  | "received"
  | "ai_review"
  | "planned"
  | "in_development"
  | "shipped"
  | "declined"
  | "already_exists";

export interface ClarificationMessage {
  role: "user" | "assistant";
  content: string;
  createdAt: string;
}

export interface FeatureRequestPrdOutline {
  problemStatement: string;
  goals: string[];
  userStories: string[];
  acceptanceCriteria: string[];
  nonGoals?: string[];
}

export interface FeatureRequestAssessment {
  businessFit: "strong" | "moderate" | "weak" | "out_of_scope";
  targetUser: "buyer" | "supplier" | "both" | "unknown";
  verdict: string;
  reasoning: string[];
  suggestedNextStep: string;
  prdOutline?: FeatureRequestPrdOutline;
}

export interface FeatureRequest {
  id: string;
  buyerId: string;
  projectId?: string | null;
  submitterEmail?: string | null;
  title: string;
  description: string;
  requestType: FeatureRequestType;
  currentPain: string | null;
  status: FeatureRequestStatus;
  devQueueStatus: DevQueueStatus | null;
  declineReason: string | null;
  existingFeatureUrl: string | null;
  aiFeedback: string | null;
  aiAssessment: FeatureRequestAssessment | null;
  clarificationThread: ClarificationMessage[];
  createdAt: string;
  updatedAt: string;
}

export type DevQueueStatus =
  | "queued"
  | "building"
  | "in_review"
  | "fix_needed"
  | "ready_for_approval"
  | "shipped";

export type DevTaskStatus = "backlog" | "in_progress" | "in_review" | "done";

export interface FeatureDevTask {
  id: string;
  featureRequestId: string;
  title: string;
  description: string | null;
  status: DevTaskStatus;
  sortOrder: number;
  createdAt: string;
  updatedAt: string;
}

export type PrReviewStatus = "pending" | "ai_review" | "fix_needed" | "ready" | "approved" | "rejected";

export interface FeaturePullRequest {
  id: string;
  featureRequestId: string;
  prNumber: number;
  prUrl: string;
  branch: string | null;
  headSha: string | null;
  reviewStatus: PrReviewStatus;
  createdAt: string;
  updatedAt: string;
}

export type CodeReviewVerdict = "pass" | "fix_needed" | "reject" | "approve_ship";

export interface CodeReviewFinding {
  severity: "blocking" | "non_blocking";
  category: string;
  message: string;
  file?: string;
}

export interface FeatureCodeReview {
  id: string;
  featureRequestId: string;
  prId: string | null;
  reviewerType: "ai" | "human";
  verdict: CodeReviewVerdict;
  summary: string;
  findings: CodeReviewFinding[];
  createdAt: string;
}

export type ActivityActorType = "customer" | "ai" | "employee" | "system";

export interface FeatureRequestActivity {
  id: string;
  featureRequestId: string;
  actorType: ActivityActorType;
  actorEmail: string | null;
  event: string;
  message: string;
  metadata: Record<string, unknown>;
  createdAt: string;
}

export interface DevFeatureDetail extends FeatureRequest {
  buyerEmail?: string;
  buyerName?: string | null;
  tasks: FeatureDevTask[];
  pullRequests: FeaturePullRequest[];
  reviews: FeatureCodeReview[];
  activityLog: FeatureRequestActivity[];
}

export interface InternalInboxItem extends FeatureRequest {
  buyerEmail?: string;
  buyerName?: string | null;
}

export interface InternalDashboardStats {
  total: number;
  features: number;
  bugs: number;
  inPipeline: number;
  awaitingApproval: number;
}

export const DEV_QUEUE_STATUS_LABELS: Record<DevQueueStatus, string> = {
  queued: "Queued",
  building: "Started working",
  in_review: "PR / AI review",
  fix_needed: "Fix needed",
  ready_for_approval: "Ready to ship",
  shipped: "Shipped",
};

/** Code Robo pipeline order for employee board columns */
export const JAL_PIPELINE: DevQueueStatus[] = [
  "queued",
  "building",
  "in_review",
  "fix_needed",
  "ready_for_approval",
  "shipped",
];

/** @deprecated use JAL_PIPELINE */
export const SHIPFLOW_PIPELINE = JAL_PIPELINE;

export const REQUEST_TYPE_LABELS: Record<FeatureRequestType, string> = {
  feature: "Feature",
  bug: "Bug",
};

export const DEV_TASK_STATUS_LABELS: Record<DevTaskStatus, string> = {
  backlog: "Backlog",
  in_progress: "In progress",
  in_review: "In review",
  done: "Done",
};

export const FEATURE_REQUEST_STATUS_LABELS: Record<FeatureRequestStatus, string> = {
  received: "Received",
  ai_review: "AI Review",
  planned: "Planned",
  in_development: "In Development",
  shipped: "Shipped",
  declined: "Declined",
  already_exists: "Already Exists",
};

export const FEATURE_REQUEST_STATUS_DESCRIPTIONS: Record<FeatureRequestStatus, string> = {
  received: "Submitted — entering product discovery",
  ai_review: "AI is checking business fit and gathering missing context",
  planned: "Accepted — requirements captured, queued for build",
  in_development: "Engineering is implementing this feature",
  shipped: "Live in your workspace",
  declined: "Not aligned with product direction right now",
  already_exists: "You already have this — see where to find it",
};

export interface User {
  id: string;
  email: string;
  name: string | null;
  avatarUrl: string | null;
  role: UserRole;
  buyerVerificationStatus: BuyerVerificationStatus;
  pricingTier: PricingTier;
  companyName: string | null;
  createdAt: string;
}

export interface ApiError {
  error: string;
  code?: string;
}

/** Code Robo Studio — per-product workspace attached to a GitHub repo */
export interface JalProjectContext {
  profile: "travel" | "generic";
  productName: string;
  productContext: string;
  stackContext: string;
  existingFeatures: Array<{
    keywords: string[];
    name: string;
    url: string;
    description: string;
  }>;
  outOfScopeTerms: string[];
  primaryUserLabels: string[];
  feedbackTabUrl: string;
}

export interface JalProject {
  id: string;
  ownerUserId: string;
  name: string;
  githubRepo: string;
  jalContext: JalProjectContext;
  repoScannedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface JalProjectPublic extends JalProject {
  githubConfigured: boolean;
  embedUrl: string;
}

export interface JalRepoScanResult {
  productName: string;
  productContext: string;
  stackContext: string;
  detectedStack: string[];
  existingFeatures: JalProjectContext["existingFeatures"];
  treeSample: string[];
}
