# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

- Inferred from the requested student schedules and work-shift flows: students and young workers balancing classes, hourly shifts, daily expenses, and savings goals.
- Their likely operating moment is checking the plan between classes or shifts, often on a phone. This context is inferred, not user-confirmed.

## Product Purpose

FlowTrack helps users connect their study schedule, planned and completed work, spending, and savings goals so they can understand the financial effect of their choices.

## Positioning

The requested differentiator is translating money into work time and linking schedule conflicts, actual earned income, cash-flow pressure, and goal completion in one workflow.

## Operating Context

- Users manage recurring weekly classes, date-specific exams, one-off or repeated weekly shifts, expenses, and savings goals.
- The dashboard is intended to make recent cash flow and the time-cost of spending quickly scannable.
- The mobile-first usage context is inferred from the planned future Android client; the requested deliverable here is a web SPA.

## Capabilities and Constraints

- Backend: Spring Boot, JPA, MySQL, and JSON responses wrapped in `ApiResponse`.
- The web client is a static SPA at `src/main/resources/static/index.html` and consumes the `/api/v1` API.
- Only completed shifts count as earned income. Planned shifts are forecasts, not earned wages.
- Class schedules recur by weekday; exams occur on specific dates. Conflicting work shifts are blocked.
- Currency was not specified. The SPA may display monetary values as VND as a clearly replaceable presentation default; no currency is persisted by the API.
- Financial projections and comparisons must use actual API data; the interface must not present invented data as real.

## Brand Commitments

- Product name: FlowTrack.
- No existing logo, visual identity, brand colors, or voice guide was found in the repository. No visual direction was confirmed by the user.

## Evidence on Hand

- Repository domain models, service logic, and API contracts are the available product evidence.
- No verified customer data, testimonials, benchmarks, or sample financial records are present. Do not invent these.

## Product Principles

- Keep completed earnings distinct from planned income.
- Protect study and exam time from conflicting shifts.
- Make the labor-time cost of expenses legible.
- Show uncertainty when actual data cannot support a projection.
- Keep core financial calculations in the backend.
