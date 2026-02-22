package com.example.videostream;

import io.vertx.core.DeploymentOptions;
import io.vertx.core.ThreadingModel;
import io.vertx.core.Vertx;
import io.vertx.core.VertxOptions;

public class Main {

    public static void main(String[] args) {
        System.out.println("Main started...");
        VertxOptions options = new VertxOptions();
        Vertx vertx = Vertx.vertx(options);
        System.out.println("Vertx instance created.");

        // Deploy VideoVerticle
        // Note: ThreadingModel.VIRTUAL_THREAD caused issues in this env, reverting to standard.
        // In a proper environment, one would use: .setThreadingModel(ThreadingModel.VIRTUAL_THREAD)
        DeploymentOptions deployOptions = new DeploymentOptions();

        vertx.deployVerticle(new VideoVerticle(), deployOptions)
             .onSuccess(id -> System.out.println("Deployed VideoVerticle successfully"))
             .onFailure(err -> {
                 System.err.println("Failed to deploy VideoVerticle: " + err.getMessage());
                 err.printStackTrace();
             });
    }
}
