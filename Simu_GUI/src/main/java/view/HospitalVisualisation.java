package view;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import simu.model.HospitalStatus;

/**
 * Draws the hospital: the five service points, their queues and the patient routes.
 * Green circles are busy service points, grey circles are free and the small
 * squares are waiting patients.
 */
public class HospitalVisualisation extends Canvas implements IVisualisation {

    /** Used for drawing on the canvas */
    private GraphicsContext gc;

    /** Names of the service points (same order as in MyEngine) */
    private static final String[] NAMES = {
            "Registration", "Triage", "Emergency", "Non-emergency", "Lab"
    };

    /** X coordinate of the centre of each service point circle */
    private static final int[] X = {140, 310, 510, 510, 650};

    /** Y coordinate of the centre of each service point circle */
    private static final int[] Y = {220, 220, 110, 330, 220};

    /** Size (radius) of the service point circles */
    private static final int RADIUS = 32;

    /** How many waiting patients are drawn as squares */
    private static final int MAX_SQUARES = 6;

    /**
     * Creates the drawing and draws the empty hospital.
     *
     * @param w width of the drawing
     * @param h height of the drawing
     */
    public HospitalVisualisation(int w, int h) {
        super(w, h);
        gc = this.getGraphicsContext2D();
        clearDisplay();
    }

    /**
     * Draws the empty hospital.
     */
    @Override
    public void clearDisplay() {
        drawBackground();
        for (int i = 0; i < 5; i++) {
            drawServicePoint(i, 0, 0);
        }
    }

    /**
     * Shows a new patient arriving (a red dot at the entrance).
     */
    @Override
    public void newCustomer() {
        gc.setFill(Color.RED);
        gc.fillOval(15, Y[0] - 6, 12, 12);
    }

    /**
     * Draws the latest state of the hospital.
     *
     * @param status the latest numbers of the hospital
     */
    public void drawHospital(HospitalStatus status) {
        int[] waiting = status.getWaitingCounts();
        int[] serving = status.getCurrentPatientIds();

        drawBackground();

        for (int i = 0; i < 5; i++) {
            drawServicePoint(i, waiting[i], serving[i]);
        }

        // numbers at the top of the drawing
        gc.setFill(Color.BLACK);
        gc.setFont(new Font(13));
        gc.fillText("Arrived: " + status.getTotalArrivals()
                + "   Completed: " + status.getCompletedPatients()
                + "   In hospital: " + status.getPatientsStillInHospital(), 10, 20);
    }

    /**
     * Draws the background, lines and texts that do not change.
     */
    private void drawBackground() {
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, getWidth(), getHeight());

        gc.setStroke(Color.GRAY);
        gc.setLineWidth(2);

        // arrival -> registration -> triage
        gc.strokeLine(10, Y[0], X[0] - RADIUS, Y[0]);
        gc.strokeLine(X[0] + RADIUS, Y[0], X[1] - RADIUS, Y[1]);

        // triage -> emergency and triage -> non-emergency (straight lines with corners)
        gc.strokeLine(X[1] + RADIUS, Y[1], X[2] - RADIUS - 80, Y[1]);
        gc.strokeLine(X[2] - RADIUS - 80, Y[2], X[3] - RADIUS - 80, Y[3]);
        gc.strokeLine(X[2] - RADIUS - 80, Y[2], X[2] - RADIUS, Y[2]);
        gc.strokeLine(X[3] - RADIUS - 80, Y[3], X[3] - RADIUS, Y[3]);

        // treatment -> exit
        gc.strokeLine(X[2] + RADIUS, Y[2], getWidth() - 10, Y[2]);
        gc.strokeLine(X[3] + RADIUS, Y[3], getWidth() - 10, Y[3]);

        gc.setFill(Color.BLACK);
        gc.setFont(new Font(12));
        gc.fillText("Arrival", 10, Y[0] + 18);
        gc.fillText("Exit", getWidth() - 35, Y[2] - 8);
        gc.fillText("Exit", getWidth() - 35, Y[3] - 8);

        // treatment -> lab, and lab -> exit
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(2);
        gc.strokeLine(X[4] - RADIUS - 28, Y[2], X[4] - RADIUS - 28, Y[3]);
        gc.strokeLine(X[4] - RADIUS - 28, Y[4], X[4] - RADIUS, Y[4]);
        gc.strokeLine(X[4] + RADIUS, Y[4], getWidth() - 10, Y[4]);
        gc.setFill(Color.BLACK);
        gc.fillText("Exit", getWidth() - 35, Y[4] - 8);

        // ambulance patients: straight from arrival to emergency (red line)
        gc.setStroke(Color.RED);
        gc.setLineWidth(2);
        gc.strokeLine(30, Y[0], 30, 50);
        gc.strokeLine(30, 50, X[2] - RADIUS - 40, 50);
        gc.strokeLine(X[2] - RADIUS - 40, 50, X[2] - RADIUS - 40, Y[2]);

        gc.setFill(Color.RED);
        gc.fillText("Direct (ambulance)", 40, 44);

        drawLegend();
    }

    /**
     * Explains the colours at the bottom of the drawing.
     */
    private void drawLegend() {
        double y = getHeight() - 25;

        gc.setFont(new Font(12));

        // busy service point
        gc.setFill(Color.LIMEGREEN);
        gc.fillOval(10, y - 10, 14, 14);
        gc.setFill(Color.BLACK);
        gc.fillText("Busy", 30, y + 2);

        // free service point
        gc.setFill(Color.LIGHTGRAY);
        gc.fillOval(85, y - 10, 14, 14);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeOval(85, y - 10, 14, 14);
        gc.setFill(Color.BLACK);
        gc.fillText("Free", 105, y + 2);

        // waiting patient
        gc.setFill(Color.ROYALBLUE);
        gc.fillRect(160, y - 8, 10, 10);
        gc.setFill(Color.BLACK);
        gc.fillText("Waiting patient", 176, y + 2);

        // waiting emergency patient
        gc.setFill(Color.RED);
        gc.fillRect(300, y - 8, 10, 10);
        gc.setFill(Color.BLACK);
        gc.fillText("Waiting emergency patient", 316, y + 2);
    }

    /**
     * Draws one service point: circle, patient in service and waiting patients.
     *
     * @param i number of the service point (0 - 4)
     * @param waiting how many patients are waiting
     * @param patientId number of the patient being served, 0 if the point is free
     */
    private void drawServicePoint(int i, int waiting, int patientId) {

        // green = serving a patient, grey = free
        if (patientId != 0) {
            gc.setFill(Color.LIMEGREEN);
        } else {
            gc.setFill(Color.LIGHTGRAY);
        }
        gc.fillOval(X[i] - RADIUS, Y[i] - RADIUS, RADIUS * 2, RADIUS * 2);

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);
        gc.strokeOval(X[i] - RADIUS, Y[i] - RADIUS, RADIUS * 2, RADIUS * 2);

        // number of the patient in service, inside the circle
        gc.setFill(Color.BLACK);
        gc.setFont(new Font(12));
        if (patientId != 0) {
            gc.fillText("#" + patientId, X[i] - 12, Y[i] + 4);
        }

        // waiting patients as small squares in front of the circle
        // red = emergency queue, blue = other queues
        if (i == 2) {
            gc.setFill(Color.RED);
        } else {
            gc.setFill(Color.ROYALBLUE);
        }
        for (int j = 0; j < waiting && j < MAX_SQUARES; j++) {
            gc.fillRect(X[i] - RADIUS - 14 - j * 12, Y[i] - 5, 10, 10);
        }
        if (waiting > MAX_SQUARES) {
            gc.setFill(Color.BLACK);
            gc.fillText("+" + (waiting - MAX_SQUARES) + " more",
                    X[i] - RADIUS - 14 - (MAX_SQUARES - 1) * 12, Y[i] + 22);
        }

        // name above and waiting count below
        gc.setFill(Color.BLACK);
        gc.fillText(NAMES[i], X[i] - RADIUS, Y[i] - RADIUS - 8);
        gc.fillText("Waiting: " + waiting, X[i] - RADIUS, Y[i] + RADIUS + 16);
    }
}