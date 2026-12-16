package com.rn.finalexam.service;

import java.sql.SQLException;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.rn.finalexam.dao.ServiceBookingDao;
import com.rn.finalexam.model.Appointment;

import javafx.application.Platform;

/**
 * Separate Runnable executed by Thread.start() to perform JDBC INSERT
 * in the background and update JavaFX controls via Platform.runLater().
 */
public class BookServiceTask implements Runnable {

    private final Appointment appointment;
    private final ServiceBookingDao dao;
    private final BiConsumer<Integer, List<Appointment>> onSuccess;
    private final Consumer<Exception> onError;
    private final Runnable onFinished;

    public BookServiceTask(Appointment appointment, ServiceBookingDao dao,
                           BiConsumer<Integer, List<Appointment>> onSuccess,
                           Consumer<Exception> onError,
                           Runnable onFinished) {
        this.appointment = appointment;
        this.dao = dao;
        this.onSuccess = onSuccess;
        this.onError = onError;
        this.onFinished = onFinished;
    }

    @Override
    public void run() {
        try {
            int newBookingId = dao.insertAppointment(appointment);
            List<Appointment> updatedList = dao.findAllAppointments();
            Platform.runLater(() -> onSuccess.accept(newBookingId, updatedList));
        } catch (SQLException ex) {
            ex.printStackTrace();
            Platform.runLater(() -> onError.accept(ex));
        } catch (IllegalArgumentException ex) {
            Platform.runLater(() -> onError.accept(ex));
        } catch (Exception ex) {
            ex.printStackTrace();
            Platform.runLater(() -> onError.accept(ex));
        } finally {
            Platform.runLater(onFinished);
        }
    }
}