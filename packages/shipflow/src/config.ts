export type ShipFlowExistingFeature = {
  keywords: string[];
  name: string;
  url: string;
  description: string;
};

export type ShipFlowProfile = "travel" | "generic";

export type ShipFlowContext = {
  profile: ShipFlowProfile;
  productName: string;
  productContext: string;
  stackContext: string;
  existingFeatures: ShipFlowExistingFeature[];
  outOfScopeTerms: string[];
  primaryUserLabels: string[];
  feedbackTabUrl: string;
};

const TRAVEL_EXISTING: ShipFlowExistingFeature[] = [
  {
    keywords: ["search flight", "flight search", "compare fare", "book flight"],
    name: "Flight search & booking",
    url: "/search/flights",
    description: "Search, compare, and book flights with live fare rules.",
  },
  {
    keywords: ["hotel", "stay", "room", "accommodation"],
    name: "Hotel booking",
    url: "/search/hotels",
    description: "Find and book hotels with cancellation policies shown upfront.",
  },
  {
    keywords: ["itinerary", "trip plan", "day plan", "schedule"],
    name: "Trip itinerary builder",
    url: "/trips",
    description: "Build and share day-by-day itineraries for a trip.",
  },
  {
    keywords: ["payment", "checkout", "wallet", "pay now"],
    name: "Checkout & payments",
    url: "/checkout",
    description: "Secure checkout with saved payment methods.",
  },
  {
    keywords: ["cancellation", "refund", "modify booking", "reschedule"],
    name: "Booking changes & refunds",
    url: "/bookings",
    description: "Cancel, modify, or reschedule from the bookings hub.",
  },
  {
    keywords: ["feature request", "product feedback", "roadmap"],
    name: "Feature request & AI product review",
    url: "/feedback",
    description: "Submit ideas; AI reviews fit and tracks delivery status.",
  },
];

const GENERIC_EXISTING: ShipFlowExistingFeature[] = [
  {
    keywords: ["feature request", "product feedback", "roadmap", "bug report"],
    name: "Feature request & feedback",
    url: "/feedback",
    description: "Submit product ideas and track delivery status.",
  },
  {
    keywords: ["dashboard", "home", "overview"],
    name: "User dashboard",
    url: "/dashboard",
    description: "Main workspace for day-to-day product usage.",
  },
  {
    keywords: ["settings", "profile", "account"],
    name: "Account settings",
    url: "/settings",
    description: "Manage profile, preferences, and account security.",
  },
];

const PRESETS: Record<ShipFlowProfile, Omit<ShipFlowContext, "profile">> = {
  travel: {
    productName: "Travel app",
    productContext: `This is a consumer/travel-agent travel booking product.
Core jobs-to-be-done:
- Search and book flights, hotels, and packages
- Manage itineraries, travelers, and documents
- Handle payments, cancellations, and refunds
- Send booking confirmations and trip updates

We do NOT build: supplier onboarding, GST compliance, procurement ERP, crypto, social networks.`,
    stackContext: `Travel app monorepo (adapt to repo layout from code samples):
- Backend API service + relational or edge database
- React web or mobile-friendly frontend
- Booking, search, and payments modules
- Prefer minimal, focused changes (max 4 files)`,
    existingFeatures: TRAVEL_EXISTING,
    outOfScopeTerms: [
      "supplier onboarding", "gst", "procurement", "vendor compliance",
      "cryptocurrency", "dating app", "payroll software",
    ],
    primaryUserLabels: ["traveler", "agent", "admin"],
    feedbackTabUrl: "/feedback",
  },
  generic: {
    productName: "Product",
    productContext: `This is a SaaS product. Evaluate feature requests against the product's core user workflows,
not against a fixed industry template. Prefer reusable capabilities over one-off custom work.`,
    stackContext: `Application monorepo — infer stack from repository code samples.
Prefer minimal, focused changes (max 4 files). Match existing patterns in apps/ and packages/.`,
    existingFeatures: GENERIC_EXISTING,
    outOfScopeTerms: [
      "cryptocurrency", "crypto wallet", "blockchain nft",
    ],
    primaryUserLabels: ["end user", "admin", "both"],
    feedbackTabUrl: "/feedback",
  },
};

function parseProfile(raw: string | undefined): ShipFlowProfile {
  const value = raw?.trim().toLowerCase();
  if (value === "travel") return "travel";
  return "generic";
}

function parseJsonFeatures(raw: string | undefined): ShipFlowExistingFeature[] | null {
  if (!raw?.trim()) return null;
  try {
    const parsed = JSON.parse(raw) as ShipFlowExistingFeature[];
    if (!Array.isArray(parsed) || parsed.length === 0) return null;
    return parsed.filter(
      (f) => f.name && f.url && Array.isArray(f.keywords) && f.description,
    );
  } catch {
    console.warn("[jal] Invalid JAL_EXISTING_FEATURES JSON — using preset catalog");
    return null;
  }
}

function parseList(raw: string | undefined, fallback: string[]): string[] {
  if (!raw?.trim()) return fallback;
  return raw.split(",").map((s) => s.trim()).filter(Boolean);
}

export type JalEnvConfig = {
  JAL_PROFILE?: string;
  JAL_PRODUCT_NAME?: string;
  JAL_PRODUCT_CONTEXT?: string;
  JAL_STACK_CONTEXT?: string;
  JAL_EXISTING_FEATURES?: string;
  JAL_OUT_OF_SCOPE?: string;
  JAL_USER_LABELS?: string;
  JAL_FEEDBACK_URL?: string;
  /** @deprecated use JAL_* — still read for backward compatibility */
  SHIPFLOW_PROFILE?: string;
  SHIPFLOW_PRODUCT_NAME?: string;
  SHIPFLOW_PRODUCT_CONTEXT?: string;
  SHIPFLOW_STACK_CONTEXT?: string;
  SHIPFLOW_EXISTING_FEATURES?: string;
  SHIPFLOW_OUT_OF_SCOPE?: string;
  SHIPFLOW_USER_LABELS?: string;
  SHIPFLOW_FEEDBACK_URL?: string;
};

/** @deprecated use JalEnvConfig */
export type ShipFlowEnvConfig = JalEnvConfig;

function envStr(config: JalEnvConfig, jalKey: keyof JalEnvConfig, legacyKey: keyof JalEnvConfig): string | undefined {
  const v = config[jalKey] ?? config[legacyKey];
  return typeof v === "string" ? v : undefined;
}

/** Load Code Robo product context from env vars or a config record. */
export function loadJalContext(config: JalEnvConfig): ShipFlowContext {
  const profile = parseProfile(envStr(config, "JAL_PROFILE", "SHIPFLOW_PROFILE"));
  const preset = PRESETS[profile];

  const customFeatures = parseJsonFeatures(envStr(config, "JAL_EXISTING_FEATURES", "SHIPFLOW_EXISTING_FEATURES"));
  const productName = envStr(config, "JAL_PRODUCT_NAME", "SHIPFLOW_PRODUCT_NAME")?.trim() || preset.productName;

  return {
    profile,
    productName,
    productContext: envStr(config, "JAL_PRODUCT_CONTEXT", "SHIPFLOW_PRODUCT_CONTEXT")?.trim() || preset.productContext,
    stackContext: envStr(config, "JAL_STACK_CONTEXT", "SHIPFLOW_STACK_CONTEXT")?.trim() || preset.stackContext,
    existingFeatures: customFeatures ?? preset.existingFeatures,
    outOfScopeTerms: parseList(envStr(config, "JAL_OUT_OF_SCOPE", "SHIPFLOW_OUT_OF_SCOPE"), preset.outOfScopeTerms),
    primaryUserLabels: parseList(envStr(config, "JAL_USER_LABELS", "SHIPFLOW_USER_LABELS"), preset.primaryUserLabels),
    feedbackTabUrl: envStr(config, "JAL_FEEDBACK_URL", "SHIPFLOW_FEEDBACK_URL")?.trim() || preset.feedbackTabUrl,
  };
}

/** @deprecated use loadJalContext */
export const loadShipFlowContext = loadJalContext;

export function getJalContext(config: JalEnvConfig): ShipFlowContext {
  return loadJalContext(config);
}

/** @deprecated use getJalContext */
export const getShipFlowContext = getJalContext;

/** Fallback when triage runs without env (tests / legacy callers). */
export function getDefaultJalContext(): ShipFlowContext {
  return { profile: "generic", ...PRESETS.generic };
}

/** @deprecated use getDefaultJalContext */
export const getDefaultShipFlowContext = getDefaultJalContext;

export function buildExistingFeaturesCatalog(ctx: ShipFlowContext): string {
  return ctx.existingFeatures.map(
    (f) => `- ${f.name} (${f.url}): ${f.description} [keywords: ${f.keywords.join(", ")}]`,
  ).join("\n");
}

export function matchExistingFeature(
  text: string,
  ctx: ShipFlowContext,
): ShipFlowExistingFeature | null {
  const lower = text.toLowerCase();
  let best: ShipFlowExistingFeature | null = null;
  let bestScore = 0;

  for (const feature of ctx.existingFeatures) {
    const score = feature.keywords.filter((k) => lower.includes(k)).length;
    if (score > bestScore) {
      bestScore = score;
      best = feature;
    }
  }

  return bestScore > 0 ? best : null;
}

export function looksOutOfScope(text: string, ctx: ShipFlowContext): boolean {
  const lower = text.toLowerCase();
  return ctx.outOfScopeTerms.some((term) => lower.includes(term));
}

export function jalBranding(_ctx?: ShipFlowContext): string {
  return "Code Robo";
}

/** @deprecated use jalBranding */
export const shipFlowBranding = jalBranding;
