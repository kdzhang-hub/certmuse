# syntax=docker/dockerfile:1.7
FROM node:22.22.0-alpine@sha256:e4bf2a82ad0a4037d28035ae71529873c069b13eb0455466ae0bc13363826e34 AS admin-build

WORKDIR /workspace
# 本地/国内网络构建：默认使用 npm 国内镜像，海外环境可传 --build-arg 覆盖。
ARG NPM_CONFIG_REGISTRY=https://registry.npmmirror.com
ENV NPM_CONFIG_REGISTRY=${NPM_CONFIG_REGISTRY}
ARG VITE_APP_IMPORT_MOCK=false
ENV VITE_APP_IMPORT_MOCK=${VITE_APP_IMPORT_MOCK}

RUN npm install --global pnpm@10.34.5

# Keep dependency resolution in its own layer. Source-only edits then reuse the
# fetched pnpm store, while the lockfile remains the sole dependency authority.
COPY front/admin/package.json front/admin/pnpm-lock.yaml front/admin/pnpm-workspace.yaml ./
RUN --mount=type=cache,target=/pnpm/store \
    pnpm fetch --frozen-lockfile --store-dir /pnpm/store

COPY front/admin/ ./
# The source checkout may omit ignored production env files. Use the tracked
# local-stack profile so API paths and client identity are always defined.
COPY front/admin/.env.demo ./.env.production
ENV VITE_APP_CLIENT_ID=e5cd7e4891bf95d1d19206ce24a7b32e
RUN --mount=type=cache,target=/pnpm/store \
    pnpm install --offline --frozen-lockfile --store-dir /pnpm/store \
    && pnpm build

FROM node:22.22.0-alpine@sha256:e4bf2a82ad0a4037d28035ae71529873c069b13eb0455466ae0bc13363826e34 AS student-build

WORKDIR /workspace
ARG NPM_CONFIG_REGISTRY=https://registry.npmmirror.com
ENV NPM_CONFIG_REGISTRY=${NPM_CONFIG_REGISTRY}

RUN npm install --global pnpm@10.34.5

COPY front/student/package.json front/student/pnpm-lock.yaml front/student/pnpm-workspace.yaml ./
RUN --mount=type=cache,target=/pnpm/store \
    pnpm fetch --frozen-lockfile --store-dir /pnpm/store

COPY front/student/ ./
# This profile also isolates learner chunks under /student-assets/.
COPY front/student/.env.demo ./.env.production
ENV VITE_APP_CLIENT_ID=e5cd7e4891bf95d1d19206ce24a7b32e
RUN --mount=type=cache,target=/pnpm/store \
    pnpm install --offline --frozen-lockfile --store-dir /pnpm/store \
    && pnpm build

FROM nginx:1.28.0-alpine@sha256:30f1c0d78e0ad60901648be663a710bdadf19e4c10ac6782c235200619158284

ARG CERTMUSE_SOURCE_REVISION
LABEL org.opencontainers.image.revision=$CERTMUSE_SOURCE_REVISION \
      org.opencontainers.image.title="CertMuse unified frontend"

ENV MINIO_UPSTREAM=minio:9000

COPY --from=admin-build /workspace/dist /usr/share/nginx/html
COPY --from=student-build /workspace/dist /usr/share/nginx/html/student-assets
COPY --from=student-build /workspace/dist/index.html /usr/share/nginx/html/student-index.html
COPY docker/stale-chunk-reload.js /usr/share/nginx/html/stale-chunk-reload.js
COPY docker/nginx.conf /etc/nginx/templates/default.conf.template

EXPOSE 80
