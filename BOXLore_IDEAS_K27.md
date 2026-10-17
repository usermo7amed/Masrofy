# Masrofy K27: richer, local-first experience

Inspired by product principles in boxlore, without copying code or assets:

- A personalized "For you this month" rail on Home.
- Deterministic, on-device insight ranking from the user's own expense history.
- Budget-near-limit warnings.
- Month-over-month category rise and drop cards.
- Largest-category discovery card.
- Direct path from each insight to Analytics.
- Graceful empty-state insight for new users.
- No network, cloud model, account, tracking identifier, or remote recommendation service.

Implemented in this pass:
- Curiosity cards, reframed as local savings **Challenges** on Home (trim the top category by 10%, notice a frequent category) — `SmartSpendingInsights.buildChallenges`.
- Home rail dismissal: a close button on each "For you" insight and each Challenge card hides it for the current session — no account, no sync, no persistence to a server.
- A compact **Monthly Briefing** card on the Insights screen, generated only from `AnalyticsDashboard.InsightsSnapshot` — one sentence, deterministic, no generative model.

Still intentionally deferred:
- User-controlled smart notifications (would need a new permission + scheduling flow; out of scope for a local-only pass).
- Persisting dismissed insights across app restarts (currently session-only; would require a Room schema migration).
