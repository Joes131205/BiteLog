# BiteLog

BiteLog is a personal food-diary mobile application built to help users remember memorable meals from local food stalls, street vendors, and small eateries. Users can quickly log dishes, track prices and 1–5 ratings, save stall details, and view personal dining summaries on a dashboard.

## Features

-   **User Authentication:** Account registration, login, and persistent JWT-based sessions.
-   **Personal Dashboard:** Summarizes total logged entries, saved stalls, cumulative spending (`Rp`), and the user's most-visited stall alongside recent meal logs.
-   **Quick Add Logging:** Fast meal entry with inline stall creation, dish reuse/autofill from previous entries, optional photo attachment, price, rating (1–5), and tasting notes.
-   **Food & Stall Management:** View, edit, and delete saved foods and stalls (including stall notes and location notes).
-   **Profile & Theme Preferences:** View account details, switch between Light and Dark Mode, and sign out.

## Tech Stack

-   **Mobile (`mobile/`):** Android (Kotlin), ViewBinding, Material Components, Retrofit + Gson, Coroutines
-   **Backend (`server/`):** Node.js, Express, TypeScript, Drizzle ORM, PostgreSQL (Neon), Zod, bcrypt, JSON Web Tokens (JWT)

## Project Structure

```text
BiteLog/
├── mobile/   # Native Android application (Kotlin)
└── server/   # Express + TypeScript REST API & Drizzle schema
```

## Getting Started

### 1. Backend (`server/`)

1. Navigate to the server directory and install dependencies:
    ```bash
    cd server
    npm install
    ```
2. Create a `.env` file from `.env.example` and set your environment variables:
    ```env
    DATABASE_URL=postgresql://user:password@host/neondb?sslmode=require
    PORT=3000
    JWT_SECRET=replace-with-a-long-random-secret
    ```
3. Run database migrations and start the development server:
    ```bash
    npm run db:migrate
    npm run dev
    ```
    For production:
    ```bash
    npm run build
    npm start
    ```

### 2. Mobile App (`mobile/`)

1. Open the `mobile/` folder in **Android Studio** and allow Gradle to sync.
2. Check `BASE_URL` in `mobile/app/src/main/java/com/example/bitelog/api/ApiClient.kt` (currently set to `https://bitelog1312.vercel.app/`). If testing against a local server from the Android Emulator, update it to `http://10.0.2.2:3000/`.
3. Build and run the app on an Android emulator or physical device (Android 8.0 / API 26+).

## API Endpoints

-   **Auth (`/auth`):** `POST /register`, `POST /login`, `GET /me`
-   **Foods (`/foods`):** `POST /`, `GET /`, `GET /:id`, `PUT /:id`, `DELETE /:id` _(requires Bearer token)_
-   **Stalls (`/stalls`):** `POST /`, `GET /`, `GET /:id`, `PUT /:id`, `DELETE /:id` _(requires Bearer token)_

e.g Bearer 1234
