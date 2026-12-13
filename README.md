# AptiGen Backend

AptiGen is an AI-powered aptitude practice platform that turns photos of notes and question papers into timed mock tests. This Spring Boot backend handles test generation, scoring, accounts, the AG coin wallet, and contests.

[Frontend repository](https://github.com/raju777g/AptiGen-Frontend) · [Live demo](https://aptigenai.netlify.app)

## Features

- **AI mock-test generation** — Gemini processes images directly for handwritten or multilingual input. For printed English, OCR.space extracts the text and Groq structures it into multiple-choice questions using `openai/gpt-oss-20b`.
- **Admin question review** — Extract questions from multiple image batches, review and edit them, then save the final mock test.
- **Timed tests and scoring** — The backend checks the time limit, grades submissions, and saves scores and submitted answers. Users can review their answers after submitting regular tests.
- **Authentication** — Email and password registration with email verification, plus Google and GitHub OAuth2 login. The application uses cookie-based sessions.
- **AG coin wallet and payments** — Track coin transactions, award signup bonuses, charge for generating or taking tests, and process coin top-ups through Razorpay with webhook signature verification.
- **Public test marketplace** — Browse and take published tests. Creators can earn a share of coins spent on their tests, and eligible attempts with a perfect score can earn cashback.
- **Practice activity** — Earn rewards for daily check-ins, view accuracy by question topic, and receive notifications.
- **Weekly contests** — Enter scheduled tests with a configurable coin entry fee. Top finishers earn coin prizes.

## Tech Stack

| Area | Tools |
| --- | --- |
| Backend | Java 17, Spring Boot, Maven |
| Data | Spring Data JPA, MySQL, Flyway |
| AI and OCR | Gemini API, Groq API, OCR.space |
| Authentication | Spring Security, session cookies, Google and GitHub OAuth2 |
| Payments | Razorpay |
| Email | SMTP |
| Hosting | Oracle Cloud VM for the backend and database, Netlify for the frontend |

## Project Structure

```text
src/main/java/com/aptigen/
  config/          Application and security configuration
  user/            Registration, authentication, and user services
  generation/      Image processing, question generation, and test management
  attempt/         Timed test attempts, grading, and answer review
  analytics/       Dashboard statistics and topic accuracy
  wallet/          Coin balances, transactions, and gift codes
  payment/         Razorpay orders and webhook handling
  contest/         Weekly contest scheduling and rankings
  notification/    User notifications
src/main/resources/
  application.yaml
  db/migration/    Flyway SQL migrations
```

## Run Locally

### Prerequisites

- JDK 17 or later
- A running MySQL 8 instance and an empty database, such as `aptigen`
- API keys for Gemini, Groq, and OCR.space to use both image-processing workflows
- Credentials for the integrations you are configuring, including SMTP, Google and GitHub OAuth2, and Razorpay test mode

### Environment Variables

Set the variables in the shell or IDE run configuration used to start the application.

| Variable | Purpose |
| --- | --- |
| `SQL_URL` | MySQL JDBC URL, for example `jdbc:mysql://localhost:3306/aptigen` |
| `SQL_USERNAME`, `SQL_PASSWORD` | MySQL credentials |
| `GEMINI_VISION_API_KEY` | Gemini API key for processing images directly |
| `GROQ_API_KEY` | Converts extracted text into structured MCQs |
| `OCR_SPACE_API_KEY` | Extracts text from printed-English images |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP settings for verification and other emails |
| `MAIL_FROM_EMAIL` | Optional sender address. Defaults to the SMTP username. |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Google OAuth2 credentials |
| `GITHUB_CLIENT_ID`, `GITHUB_CLIENT_SECRET` | GitHub OAuth2 credentials |
| `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET` | Razorpay API credentials |
| `RAZORPAY_WEBHOOK_SECRET` | Verifies Razorpay webhook signatures |
| `FRONTEND_URL` | Frontend origin for CORS and OAuth redirects, for example `http://localhost:5173` |
| `SESSION_COOKIE_SECURE`, `SESSION_COOKIE_SAME_SITE` | For local HTTP with a same-origin frontend proxy, use `false` and `lax`. |

Keep real credentials out of Git.

### Start the Backend

From the backend repository root, run the Maven wrapper.

**Windows PowerShell**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS or Linux**

```bash
bash mvnw spring-boot:run
```

The backend listens on `http://localhost:8080`. Flyway applies the database migrations on startup.

To run the frontend locally, set `VITE_API_PROXY_TARGET=http://localhost:8080` in the frontend environment and follow its setup instructions. If you use OAuth locally, register callback URLs on the origin that serves the OAuth proxy routes.

## Razorpay Webhook Testing

Expose port `8080` using an HTTPS tunnel such as ngrok. In the Razorpay test dashboard, configure the webhook URL as `https://<tunnel-host>/api/payments/webhook`, subscribe to `payment.captured`, and use the same secret in Razorpay and `RAZORPAY_WEBHOOK_SECRET`.

## Deployment

The Spring Boot backend and MySQL database run on an Oracle Cloud VM. The Netlify frontend proxies `/api`, `/oauth2`, and `/login/oauth2` to the backend so browser requests use the frontend origin. Configure the production `FRONTEND_URL` and OAuth callback URLs to match the public frontend URL.

## Author

Built by Raju Garain · [GitHub](https://github.com/raju777g) · [LinkedIn](https://linkedin.com/in/raju-garain-581873290)
