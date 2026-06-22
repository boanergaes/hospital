package com.medscheduler;

import com.medscheduler.engine.AppointmentEngine;
import com.medscheduler.persistence.SerializationManager;

import java.io.IOException;

public final class AppContext {

    private static AppContext instance;

    private final AppointmentEngine engine;
    private final SerializationManager serializationManager;
    private String loggedInUser;

    private AppContext() {
        this.engine = new AppointmentEngine();
        this.serializationManager = new SerializationManager();
        loadData();
    }

    public static AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    public AppointmentEngine getEngine() {
        return engine;
    }

    public SerializationManager getSerializationManager() {
        return serializationManager;
    }

    public String getLoggedInUser() {
        return loggedInUser;
    }

    public void setLoggedInUser(String loggedInUser) {
        this.loggedInUser = loggedInUser;
    }

    public void saveData() {
        try {
            serializationManager.save(engine);
        } catch (IOException e) {
            System.err.println("Failed to save data: " + e.getMessage());
        }
    }

    public void loadData() {
        try {
            serializationManager.load(engine);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Starting with fresh data: " + e.getMessage());
        }
    }
}
