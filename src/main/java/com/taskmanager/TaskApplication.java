package com.taskmanager;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.ws.rs.core.Application;

@QuarkusMain
public class TaskApplication extends Application {
    public static void main(String[] args) {
        Quarkus.run(args);
    }
}