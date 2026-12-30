# The image for our own server. Build from the repo root:  docker build -f deploy/Dockerfile .
# Kept out of the root on purpose: Railway, which still builds the live site with Railpack, switches to a root Dockerfile by itself.
FROM node:24-slim AS base
WORKDIR /app
COPY package.json package-lock.json ./

FROM base AS build
RUN npm ci
# deploy/Dockerfile.dockerignore lists what comes in.
COPY . .
RUN npm run build

FROM base AS prod-deps
RUN npm ci --omit=dev

FROM node:24-slim
ENV NODE_ENV=production PORT=8080
# A small heap, and a malloc that keeps two arenas and gives memory back early: with its defaults Node sizes both for the whole machine.
# Raise the heap if the log says «heap out of memory».
ENV NODE_OPTIONS="--max-old-space-size=256 --max-semi-space-size=4" MALLOC_ARENA_MAX=2 MALLOC_TRIM_THRESHOLD_=131072 MALLOC_MMAP_THRESHOLD_=131072
WORKDIR /app
COPY --from=prod-deps /app/node_modules ./node_modules
# The server reads only these: server.mjs, server/ (with schema.sql) and the built site (build/server, build/client).
COPY package.json server.mjs ./
COPY server server
COPY --from=build /app/build build
USER node
EXPOSE 8080
CMD ["node", "server.mjs"]
