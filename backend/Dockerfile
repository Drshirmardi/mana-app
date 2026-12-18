FROM golang:1.27.5-alpine AS build
WORKDIR /src
ARG GOPROXY=https://proxy.golang.com.cn,direct
ENV GOPROXY=${GOPROXY}
COPY go.mod go.sum* ./
RUN go mod download
COPY . .
RUN CGO_ENABLED=0 go build -trimpath -ldflags="-s -w" -o /mana-server ./cmd/server
RUN CGO_ENABLED=0 go build -trimpath -ldflags="-s -w" -o /mana-migrate ./cmd/migrate

FROM alpine:3.25
RUN addgroup -S -g 10001 mana && adduser -S -D -H -u 10001 -G mana mana && apk add --no-cache ca-certificates tzdata
WORKDIR /app
COPY --from=build /mana-server /app/mana-server
COPY --from=build /mana-migrate /app/mana-migrate
COPY --from=build /src/seed /app/seed
USER mana
EXPOSE 8080
ENTRYPOINT ["/app/mana-server"]
