# Security Notes

## React Router Audit Finding

Package:
react-router-dom

Version:
7.18.2

Audit:
npm audit reports RSC Mode CSRF vulnerability.

Impact:
The application is a Vite React SPA and does not use React Server Components (RSC).

Decision:
Remain on latest stable 7.x version until an upstream patched release is available.

Review:
Monitor react-router releases and update when a patched version is published.
