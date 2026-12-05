# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [3.4.3] - 2026-12-05
### Fixed
- Subscriptions: the user limit of the invitations follows the plan in force of the laboratory. A cancelled subscription keeps the limit of its plan until the end of the paid period, and a laboratory without a subscription in force (none, or only an expired one) can no longer invite members (422, `iam.invitation.error.noSubscriptionInForce`). Before, both cases were treated as an unlimited plan.
- Subscriptions: `GET /api/v1/subscriptions?organizationId=0` answers its 400 in the language of the request.
- IAM: the OpenAPI documentation of `POST /api/v1/invitations` lists its 422 answer.

## [3.4.2] - 2026-12-05
### Security
- IAM: the bearer authorization filter no longer writes the JSON Web Token of each request to the logs. Anyone who could read the logs of the platform could reuse a token that was still valid.

## [3.4.1] - 2026-12-05
### Fixed
- Subscriptions: the `details` of the subscription and payment errors follow `Accept-Language`, in English or Spanish, like the other contexts. Before, a subscription that could not be paid, renewed, cancelled or change its plan, an organization that already had a subscription and a card declined in Niubiz test mode answered in English even when Spanish was requested.

## [3.4.0] - 2026-12-03
### Added
- US06: five wrong passwords or two-factor codes in a row lock the account for 15 minutes. While it is locked, `POST /api/v1/authentication/sign-in` answers 401 with details `account-locked` without checking the password; a successful sign-in starts the count again, and a missing two-factor code is not a failed attempt.
- IAM: invitations email an `accept-invitation` link to the invited member via `EmailService` (keeping the invitation saved if the email fails) and enforce the user limit of the organization's plan through `SubscriptionsContextFacade` (422 when reached).
- Organizations: new contact inquiries are emailed to `doofplus.team-email`, and `GET /api/v1/contact-inquiries` and `/{id}` require the internal `X-Api-Key` header (`doofplus.backoffice-key`, 401 when missing or invalid).
- Expiration of subscriptions (US53): when the paid period ends without a renewal, an `ACTIVE` or `CANCELLED` subscription becomes `EXPIRED` and stops renewing. It runs when the platform starts and every day at midnight. An expired subscription can no longer be paid, renewed, cancelled or change its plan, and the organization can select a plan again.

## [3.3.0] - 2026-12-02
### Added
- Integration tests of Manufacturing: products, master formulas, production orders (with the rejection), production batches from their execution to the release (and the release blocked by the deviation of a critical incident) and raw material lots, through the API with a JWT.
- GMP rule of the release: `POST /api/v1/production-batches/{batchId}/distribution-releases` answers 422 and leaves the batch as it is while it has a deviation that is open or submitted. Manufacturing asks Quality through `ExternalQualityService` and `QualityContextFacade`; with every deviation dispositioned or closed, the batch is released as before.

## [3.2.0] - 2026-12-02
### Added
- `POST /api/v1/invitations` accepts an optional `privilege` (`none` by default, `qa-release`, `read-only` or `no-final-release`), and the invited member takes it when signing up. Only a QA specialist or a quality manager can receive `qa-release`, the privilege that signs the release of a batch in the Web Application; an unknown privilege answers 400. Before, every invited member signed up with `none`, so nobody could sign a release.

## [3.1.1] - 2026-12-01
### Fixed
- The default `CORS_ALLOWED_ORIGINS` and `WEB_APPLICATION_URL` include the Web Application deployed at `https://doofplus-webapp-open.web.app`, so the browser can call the API from it without setting the variable.

## [3.1.0] - 2026-12-01
### Added
- Niubiz test mode (`NIUBIZ_TEST_MODE`, on by default): without merchant credentials, the payment of a subscription is approved with a `TEST-` transaction, and the test card `denied-card-token` is declined, without calling Niubiz. With credentials, the charge always goes to Niubiz.
- `GET /` redirects to the Swagger UI documentation (`/swagger-ui/index.html`) without a token, so the URL of the platform no longer answers 401.

## [3.0.0] - 2026-12-01
### Added
- OpenAPI: every request body documents an example for each field (61 operations), taken from the demo data, so Swagger UI fills a valid request for each endpoint.
- Calibration and maintenance history of each piece of equipment.
- Manufacturing publishes `IncidentRegisteredEvent` (batch, production order, description, severity and time) when an incident is registered on a production batch.
- `ManufacturingContextFacade`: other bounded contexts check whether a batch exists and read its status and the code of its production order by batch number.
- US57: `POST /api/v1/production-orders/{id}/rejections` rejects a planned production order with its reason (400 without a reason, 404 for an unknown order, 409 when the order is no longer planned). The order is `REJECTED`, keeps `rejectionReason` and can no longer be approved or started.
- Subscriptions checks through `OrganizationsContextFacade` that the organization exists: `POST /api/v1/subscriptions` answers 404 for an unknown organization.
- `EmailService` in shared, implemented with the SendGrid Mail Send API (`SENDGRID_API_KEY`, `SENDGRID_FROM_EMAIL`). Without the key, the emails are only logged.
- `SubscriptionsContextFacade`: other bounded contexts read the user limit of the plan of the current subscription of an organization (0 when unlimited or without a current subscription).
- `QualityContextFacade`: Manufacturing can check whether a batch has unresolved deviations (open or submitted).

### Changed
- The OpenAPI document no longer lists only `http://localhost:8080`: the API honors the `X-Forwarded-*` headers of the hosting proxy, so the deployed Swagger UI calls its own https URL.
- **Breaking:** the sub-resources that record an event are plural nouns: production batches `POST /executions`, `/resumptions`, `/closures` and `/distribution-releases`; batch releases `POST /approvals` and `/rejections`; raw material lots `POST /inspections` (was `PUT /inspection`), `/approvals`, `/rejections` and `/allocations`; master formulas `POST /approvals`; subscriptions `POST /cancellations`.
- `PUT /subscriptions/{id}/plan`, `PUT /production-orders/{id}/status` and `PATCH /production-batches/{id}/progress` stay singular: each resource has only one plan, status or progress, which is updated in place.
- The plan catalog (Standard Lab and Enterprise, with their prices and limits) is loaded when the platform starts; existing plans are kept.
- Subscriptions: paying, changing the plan, cancelling and reading a subscription are only for the administrator of its laboratory (403 for any other user). Creating a subscription stays public for the registration of a new laboratory.
- Subscriptions: `renew()` fails when the subscription has no paid period.
- Quality: deviations can only be closed with a root cause; major and critical deviations also require a CAPA, and closed deviations cannot be reopened.
- A path that no endpoint serves answers 404 instead of 500.

### Removed
- **Breaking:** `POST /api/v1/subscriptions/{id}/activations` and `/renewals`. A subscription is activated or renewed only by an approved payment (`POST /api/v1/subscriptions/{id}/payments`).
- **Breaking:** `POST /api/v1/plans`. The plans are the fixed catalog of DoofPlus.

## [2.0.1] - 2026-11-27
### Security
- IAM: `POST /api/v1/authentication/sign-up` and `POST /api/v1/users` no longer take the role, the privilege or the organization from the client. The first user of an organization becomes its administrator, an invited user takes the role, organization and facility of the pending invitation, and any other sign-up to an organization that already has users answers 403.


## [2.0.0] - 2026-11-24
### Changed
- **Breaking:** the state transitions of production batches are noun sub-resources: `POST /api/v1/production-batches/{id}/execution`, `/resumption`, `/closure` and `/distribution-release` replace `/start`, `/resume`, `/close` and `/release`.
- **Breaking:** batch release decisions are `POST /api/v1/batch-releases/{id}/approval` and `/rejection` instead of `PUT /approve` and `/reject`; the release id is taken from the path, not from the body.
- **Breaking:** `GET /api/v1/production-batches?batchNumber=` and `GET /api/v1/batch-releases?batchId=` replace `/by-number/{batchNumber}` and `/by-batch/{batchId}`; collections always answer a list.
- **Breaking:** subscription renewals are `POST /api/v1/subscriptions/{id}/renewals` instead of `/renewal`.

### Fixed
- Production batches: registering an incident, updating the progress or consuming materials when the batch status does not allow it answers 409 with a translated message instead of 500.

## [1.3.1] - 2026-11-17
### Added
- Contributing.md: instructions to run the API with Docker Compose and to run the tests with Gradle.
- License.md: MIT License and copyright notice.

### Changed
- README.md: the URL of the deployed API and Swagger UI, and the environment variables of production.

## [1.3.0] - 2026-11-15
### Added
- IAM: invitations of new members for administrators (`POST /api/v1/invitations`, `GET /api/v1/invitations?organizationId=`, `GET /api/v1/invitations/{id}`); 409 when the email belongs to a user who is no longer invited or to a pending invitation.
- README: URLs of the deployed API and Swagger UI, and the environment variables of production.

## [1.2.0] - 2026-11-15
### Added
- IAM: sign-up and sign-in with JWT (`/api/v1/authentication/sign-up`, `/api/v1/authentication/sign-in`) and two-factor authentication with a six-digit code; users and roles (`/api/v1/users`, `/api/v1/roles`). Only administrators list the users and read the contact inquiries.
- Lookups by id and the filters that the Web Application uses.
- Subscriptions: change the plan and the billing cycle of a subscription.

### Changed
- Quality & Compliance follows `contratos/quality-api.json`, from the class and database diagrams: 13 resources with people by name and related records by code, `PUT /{id}` to edit, `DELETE /api/v1/evidence/{id}` (409 when it is reviewed), `POST /api/v1/audit-events` and filters by code (`?batchCode=`, `?recordCode=`, `?capaCode=`...) instead of the routes by internal id. Enums are answered in UPPER_SNAKE_CASE and accepted in kebab-case. Batch releases do not change.

## [1.1.0] - 2026-11-14
### Added
- Manufacturing & Batch Management: catalog of products, master formulas, production orders and raw material lots (`/api/v1/products`, `/api/v1/master-formulas`, `/api/v1/production-orders`, `/api/v1/material-lots`), with the batch statuses of the Web Application (start, resume, release and progress).
- IoT Monitoring: ThingsBoard telemetry (`POST /api/v1/telemetry`) and equipment removal (`DELETE /api/v1/equipment/{id}`), rejected with 409 while one of its sensors is monitoring a batch.

### Changed
- Organizations & Profiles: profiles are user profiles (`/api/v1/user-profiles`), as in the Web Application.
- A state change that the current status does not allow answers 409 (`<RESOURCE>_STATE_CONFLICT`); 422 is kept for business rejections (formula not approved, payment rejected).

### Fixed
- Manufacturing: the incidents, events and consumptions of a batch are saved.
- Subscriptions: answer 503 when Niubiz is not available.

## [1.0.0] - 2026-11-13
### Added
- Shared kernel: `Result` and `ApplicationError`, RFC 9457 problem details with messages in English and Spanish, OpenAPI documentation with Swagger UI, CORS configuration, snake case naming strategy, domain event publishing and virtual threads.
- Manufacturing & Batch Management: production batches with their incidents and closing (`/api/v1/production-batches`).
- IoT Monitoring: equipment, sensors, readings and alerts (`/api/v1/equipment`, `/api/v1/sensors`, `/api/v1/readings`, `/api/v1/alerts`).
- Quality & Compliance: quality documents, deviations, evidence, CAPA plans and actions, analytical results, batch releases, audits and their findings, audit events, regulatory reports, collaboration tasks, task comments, traceability gaps and deviation trends.
- Organizations & Profiles: organization registration with RUC validation, facilities, user profiles with their notification preferences, administrative activities and contact inquiries (TS12).
- Subscriptions & Payments: plans and subscriptions with activation, renewal, cancellation and payment through the Niubiz gateway.
- Dockerfile and production profile to deploy the RESTful API with a MySQL database.
