# Video Stream Project (Vert.x 5 + Svelte 5)

This project demonstrates a video streaming backend using Vert.x 5 and Java 21, and a modern frontend using Svelte 5 (Runes).

## Prerequisites

- Java 21+
- Maven
- Node.js 20+

## Backend

The backend is a Vert.x application that serves video files with support for Range requests (HTTP 206), essential for streaming.

### Setup

1. Navigate to `backend/`.
2. Build the project:
   ```bash
   mvn clean package
   ```
3. Run the server:
   ```bash
   java -jar target/video-stream-backend-fat.jar
   ```
   The server listens on port 8080.

### Video Files

By default, the server looks for `sample.mp4` in `src/main/resources/videos/`. You can replace this file with a real video to test streaming.

### Features

- **Vert.x 5**: Uses the latest Vert.x version.
- **Virtual Threads**: Configured to use Java 21 Virtual Threads (Project Loom) for handling requests (where supported/enabled).
- **Range Support**: Custom implementation to handle `Range` headers for efficient streaming.
- **CORS**: Enabled for frontend development.

## Frontend

The frontend is a Svelte 5 application using Vite.

### Setup

1. Navigate to `frontend/`.
2. Install dependencies:
   ```bash
   npm install
   ```
3. Run the development server:
   ```bash
   npm run dev
   ```
4. Open the browser at the URL shown (usually `http://localhost:5173`).

### Features

- **Svelte 5 Runes**: Uses `$state`, `$derived`, `$effect` for reactive state management.
- **Custom Video Player**: Custom controls for Play/Pause, Seek, and Time display.
- **Buffering Indicator**: Shows a loading spinner when network is slow or buffering.
- **Responsive**: Adapts to different screen sizes.

## Notes

- The backend currently uses a dummy file generated during setup. For real testing, replace `backend/src/main/resources/videos/sample.mp4` with a valid MP4 file.
- Virtual Thread integration is set up in `Main.java` but falls back to standard threading if the environment doesn't support it or if configuration causes issues.
