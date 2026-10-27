# syntax=docker/dockerfile:1

# --- build -------------------------------------------------------------------
# Same Node major as the host, inside Angular's `engines` range.
FROM node:26.12.1-alpine AS build
WORKDIR /app

# The image bundles an older npm, and Node no longer ships Corepack to enforce
# `packageManager` — so install the npm it names, read from package.json rather
# than spelled a second time here. The field is already an install spec
# (`npm@12.0.2`), so it's passed whole.
COPY package.json package-lock.json ./
RUN npm install -g "$(node -p "require('./package.json').packageManager")"

# Dependencies first, so a source-only change reuses this layer.
RUN --mount=type=cache,target=/root/.npm npm ci

# The default `production` configuration: nothing environment-specific is built
# in, since the API host arrives at runtime through /config.json.
COPY . .
RUN npx ng build

# --- runtime -----------------------------------------------------------------
FROM nginx:1.30.6-alpine

# Includes public/config.json, the dev host. The cluster mounts its own
# config.json over it from a ConfigMap, the way the backend's env vars
# override its application.yaml defaults.
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html

# Replaces the stock server block, which has no deep-link fallback.
COPY nginx/default.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
