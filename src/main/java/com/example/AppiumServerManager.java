package com.example;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;

public class AppiumServerManager {
    private static AppiumDriverLocalService service;

    public static void start() {
        if (service != null && service.isRunning()) return;
        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .withIPAddress("127.0.0.1")
                .usingAnyFreePort();
        service = AppiumDriverLocalService.buildService(builder);
        service.start();
        if (!service.isRunning()) throw new RuntimeException("Appium failed to start.");
        System.out.println("Appium running at: " + service.getUrl());
    }

    public static void stop() {
        if (service != null) service.stop();
        service = null;
    }

    public static String getServiceUrl() {
        if (service == null || !service.isRunning()) return "http://127.0.0.1:4723/";
        return service.getUrl().toString();
    }
}
