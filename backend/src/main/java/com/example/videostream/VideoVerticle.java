package com.example.videostream;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.HttpServerOptions;
import io.vertx.core.http.HttpMethod;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.CorsHandler;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

public class VideoVerticle extends VerticleBase {

    @Override
    public Future<Void> start() {
        Router router = Router.router(vertx);

        // CORS Setup
        Set<String> allowedHeaders = new HashSet<>();
        allowedHeaders.add("x-requested-with");
        allowedHeaders.add("Access-Control-Allow-Origin");
        allowedHeaders.add("origin");
        allowedHeaders.add("Content-Type");
        allowedHeaders.add("accept");
        allowedHeaders.add("Range");

        Set<HttpMethod> allowedMethods = new HashSet<>();
        allowedMethods.add(HttpMethod.GET);
        allowedMethods.add(HttpMethod.HEAD);
        allowedMethods.add(HttpMethod.OPTIONS);

        router.route().handler(CorsHandler.create()
                .addOrigin("*")
                .allowedHeaders(allowedHeaders)
                .allowedMethods(allowedMethods));

        // Video streaming route
        router.route(HttpMethod.GET, "/video/:id").handler(this::handleVideo);
        router.route(HttpMethod.HEAD, "/video/:id").handler(this::handleVideo);

        // Check Metadata endpoint (from prompt requirements)
        router.get("/video/:id/metadata").handler(this::handleMetadata);

        HttpServerOptions options = new HttpServerOptions()
                .setTcpNoDelay(true)
                .setSendBufferSize(64 * 1024); // 64KB buffer

        HttpServer server = vertx.createHttpServer(options);

        System.out.println("Starting server on port 8080...");
        return server.requestHandler(router).listen(8080).mapEmpty();
    }

    private void handleVideo(RoutingContext ctx) {
        String id = ctx.pathParam("id");
        // For demonstration, we map "sample" to "sample.mp4"
        // In production, validate and sanitize paths!
        String filename = "sample.mp4";

        // Determine file path. Assuming run from 'backend' dir during dev
        String path = "src/main/resources/videos/" + filename;
        File file = new File(path);
        if (!file.exists()) {
            // Fallback for when running packaged jar or from different location
            path = "videos/" + filename;
            file = new File(path);
        }

        if (!file.exists()) {
            ctx.fail(404);
            return;
        }

        // Log threading info
        if (Thread.currentThread().isVirtual()) {
             // System.out.println("Streaming " + id + " on Virtual Thread");
        } else {
             // System.out.println("Streaming " + id + " on " + Thread.currentThread());
        }

        // Manual Range Handling for Video Streaming
        long fileSize = file.length();
        String range = ctx.request().getHeader("Range");

        ctx.response()
           .putHeader("Content-Type", "video/mp4")
           .putHeader("Accept-Ranges", "bytes");

        if (range == null) {
            ctx.response().sendFile(path);
        } else {
            // Parse Range Header: bytes=start-end
            long start = 0;
            long end = fileSize - 1;
            try {
                if (range.startsWith("bytes=-")) {
                    // Suffix byte range
                    long suffixLength = Long.parseLong(range.substring(7));
                    start = fileSize - suffixLength;
                    end = fileSize - 1;
                } else {
                    String[] parts = range.replace("bytes=", "").split("-");
                    if (parts.length > 0 && !parts[0].isEmpty()) {
                        start = Long.parseLong(parts[0]);
                    }
                    if (parts.length > 1 && !parts[1].isEmpty()) {
                        end = Long.parseLong(parts[1]);
                    } else {
                        end = fileSize - 1;
                    }
                }
            } catch (NumberFormatException e) {
                // Ignore malformed range
            }

            if (start >= fileSize) {
                ctx.response().setStatusCode(416)
                   .putHeader("Content-Range", "bytes */" + fileSize)
                   .end();
                return;
            }

            long length = end - start + 1;
            ctx.response()
               .setStatusCode(206)
               .putHeader("Content-Range", "bytes " + start + "-" + end + "/" + fileSize)
               .putHeader("Content-Length", String.valueOf(length))
               .sendFile(path, start, length);
        }
    }

    private void handleMetadata(RoutingContext ctx) {
        String id = ctx.pathParam("id");
        String filename = "sample.mp4";
        String path = "src/main/resources/videos/" + filename;
        File file = new File(path);
        if (!file.exists()) {
             path = "videos/" + filename;
        }

        String finalPath = path;
        // Non-blocking filesystem check
        vertx.fileSystem().props(finalPath)
            .onSuccess(props -> {
                ctx.json(new io.vertx.core.json.JsonObject()
                    .put("size", props.size())
                    .put("creationTime", props.creationTime())
                    .put("lastModifiedTime", props.lastModifiedTime())
                );
            })
            .onFailure(err -> {
                ctx.fail(404);
            });
    }
}
