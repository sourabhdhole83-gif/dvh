# DVH Frontend Plan (React)

Status: Planned for Phase 8. Start only after the backend APIs are stable.

## Why React

Largest job market and ecosystem, plenty of learning material, and it works well with a REST and JWT backend. Angular remains the alternative.

## Learning order (you know no frontend yet)

1. HTML, CSS basics, then modern JavaScript (arrow functions, destructuring, promises, async/await).
2. React basics: components, props, state, `useEffect`.
3. React Router, forms, calling an API.
4. TanStack Query for server data, a small auth context for login state.
5. TypeScript after the basics feel comfortable.

## Stack

| Concern | Choice |
| --- | --- |
| Build tool | Vite |
| Language | JavaScript first, TypeScript later |
| Routing | React Router |
| HTTP | Axios |
| Server data | TanStack Query |
| Forms | React Hook Form |
| Styling | Tailwind CSS or a component library |
| Tests | Vitest and React Testing Library |

## Folder structure

```
src/
  api/          # axios instance and one file per backend module
  auth/         # AuthContext, ProtectedRoute, login and register pages
  pages/
    customer/   # search, vehicle detail, book, my bookings, KYC
    vendor/     # my vehicles, add vehicle, bookings, tracking
    admin/      # vendor approvals, KYC review, all bookings
  components/   # shared UI: Button, Table, FormField
  hooks/        # custom hooks
```

## Pages by role

| Role | Pages |
| --- | --- |
| Public | Home, search results, vehicle detail, login, register |
| CUSTOMER | KYC upload, book vehicle, payment, my bookings |
| VENDOR | Vendor profile, add and edit vehicle, bookings, live location |
| ADMIN | Vendor approvals, KYC review, all bookings |

## Auth handling

- Keep the access token in memory (not `localStorage`) to reduce XSS risk.
- Refresh token: best kept in an `httpOnly` cookie, which needs a small backend change. Until then, accept a simpler approach for the MVP and note it as a known risk.
- On a 401 response, call the refresh endpoint once, then retry the original request; if that fails, send the user to login.
- `ProtectedRoute` checks login and role before rendering a page. The backend still enforces roles; the frontend check is only for user experience.

```javascript
import axios from "axios";                               // HTTP client

export const api = axios.create({                        // one shared client for every API call
  baseURL: import.meta.env.VITE_API_URL,                 // backend URL from the .env file
});

let accessToken = null;                                  // token kept in memory only
export const setAccessToken = (t) => { accessToken = t; }; // called after login or refresh

api.interceptors.request.use((config) => {               // runs before every request
  if (accessToken) {                                     // only when logged in
    config.headers.Authorization = `Bearer ${accessToken}`; // attach the JWT
  }
  return config;                                         // continue the request
});
```

## Backend needs for the frontend

- CORS configuration allowing the frontend origin per profile.
- Pagination and filter parameters on the vehicle search endpoint.
- Pre-signed URLs (or an upload endpoint) for images and KYC files.
- Consistent error body so forms can show field errors.

## Deployment

Static build (`npm run build`) served from an object storage bucket plus CDN, or from the same host behind a reverse proxy. Environment values are injected at build time (`VITE_API_URL`).
