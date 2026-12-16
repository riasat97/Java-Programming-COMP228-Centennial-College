package com.rn.finalexam.service;

import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

import com.rn.finalexam.dao.ServiceBookingDao;
import com.rn.finalexam.model.Appointment;

import javafx.application.Platform;

/**
 * Separate Runnable executed by Thread.start() to perform JDBC SELECT
 * in the background and populate the TableView via Platform.runLater().
 */
public class ViewBookingsTask implements Runnable {

    private final ServiceBookingDao dao;
    private final Consumer<List<Appointment>> onSuccess;
    private final Consumer<Exception> onError;
    private final Runnable onFinished;

    public ViewBookingsTask(ServiceBookingDao dao,
                            Consumer<List<Appointment>> onSuccess,
                            Consumer<Exception> onError,
                            Runnable onFinished) {
        this.dao = dao;
        this.onSuccess = onSuccess;
        this.onError = onError;
        this.onFinished = onFinished;
    }

    @Override
    public void run() {
        try {
            List<Appointment> bookings = dao.findAllAppointments();
            Platform.runLater(() -> onSuccess.accept(bookings));
        } catch (SQLException ex) {
            ex.printStackTrace();
            Platform.runLater(() -> onError.accept(ex));
        } catch (Exception ex) {
            ex.printStackTrace();
            Platform.runLater(() -> onError.accept(ex));
        } finally {
            Platform.runLater(onFinished);
        }
    }
}