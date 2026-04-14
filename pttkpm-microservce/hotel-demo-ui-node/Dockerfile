# syntax=docker/dockerfile:1.6

FROM node:20-alpine AS build
WORKDIR /app

COPY hotel-demo-ui-node/package.json hotel-demo-ui-node/package-lock.json ./hotel-demo-ui-node/
RUN --mount=type=cache,target=/root/.npm cd hotel-demo-ui-node && npm ci

COPY hotel-demo-ui-node ./hotel-demo-ui-node
RUN cd hotel-demo-ui-node && npm run build

FROM nginx:1.27-alpine
COPY hotel-demo-ui-node/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/hotel-demo-ui-node/dist /usr/share/nginx/html

EXPOSE 80

