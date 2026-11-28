
package com.mycompany.chargedparticlesimulator.visualization;

import com.mycompany.chargedparticlesimulator.model.*;
import com.mycompany.chargedparticlesimulator.physics.SimulationState;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.List;
// Handles the visual representation of the charged particle simulation
public class SimulationCanvas extends Canvas {
// Stores the particle and electric field used in the simulation
    private Particle particle;
    private ElectricField field;
// Distance between the two parallel plates in meters
    private double plateGap = 0.05;
// Stores the analytical and numerical simulation results
    private List<SimulationState> analytical = List.of();
    private List<SimulationState> numerical = List.of();
// Represents the particle's state at the current simulation time
    private SimulationState current;
// Controls which simulation elements are visible on the canvas
    private boolean showGrid = true;
    private boolean showField = true;
    private boolean showTrajectory = true;
    private boolean showVectors = true;
// Converts physical coordinates into screen pixel coordinates
    private double horizontalScale = 500;
    private double verticalScale = 500;
// Defines the origin of the simulation coordinate system on the canvas
    private double originX;
    private double originY;
// Defines the color palette used for the simulation visualization
    private static final Color BACKGROUND =
            Color.web("#171122");

    private static final Color GRID =
            Color.web("#38294B");

    private static final Color GRID_AXIS =
            Color.web("#7650A8");

    private static final Color PLATE =
            Color.web("#C5A7F2");

    private static final Color FIELD_COLOR =
            Color.web("#B68AF0");

    private static final Color ANALYTICAL_COLOR =
            Color.web("#C084FC");

    private static final Color NUMERICAL_COLOR =
            Color.web("#F0ABFC");

    private static final Color POSITIVE_PARTICLE =
            Color.web("#A78BFA");

    private static final Color NEGATIVE_PARTICLE =
            Color.web("#F0ABFC");

    private static final Color VECTOR_COLOR =
            Color.web("#FBBF9A");

    private static final Color TEXT_COLOR =
            Color.web("#E8DDF8");
// Initializes the canvas and redraws it whenever its dimensions change
    public SimulationCanvas(double width, double height) {

        super(width, height);
// Listeners ensure the simulation is redrawn when the canvas is resized
        widthProperty().addListener(
                (obs, oldValue, newValue) -> draw());

        heightProperty().addListener(
                (obs, oldValue, newValue) -> draw());

        draw();
    }
// Sets the simulation parameters and stores the calculated results
    public void setExperiment(
            Particle particle,
            ElectricField field,
            double plateGap,
            List<SimulationState> analytical,
            List<SimulationState> numerical) {

        this.particle = particle;
        this.field = field;
        this.plateGap = plateGap;
// Uses empty lists if no simulation results are provided
        this.analytical = analytical == null
                ? List.of() : analytical;

        this.numerical = numerical == null
                ? List.of() : numerical;
// Resets the current state when a new experiment is loaded
        current = null;
// Adjusts the coordinate scale before drawing the new experiment
        calculateScale();
        draw();
    }
// Updates the current particle state during the simulation
    public void setCurrent(SimulationState state) {

        current = state;
        draw();
    }
// Updates the visibility of the grid, field, trajectory, and vectors
    public void setDisplayOptions(
            boolean grid,
            boolean electricField,
            boolean trajectory,
            boolean vectors) {

        showGrid = grid;
        showField = electricField;
        showTrajectory = trajectory;
        showVectors = vectors;

        draw();
    }
// Calculates the conversion factors between physical and screen coordinates
    private void calculateScale() {

        double width = getWidth();
        double height = getHeight();
// Defines the drawing boundaries and margins of the canvas
        double left = 80;
        double right = width - 35;

        double top = 55;
        double bottom = height - 55;
// Determines the maximum horizontal position from the simulation results
        double maxX = 0.01;

        List<SimulationState> states =
                !analytical.isEmpty() ? analytical : numerical;
// Finds the maximum horizontal displacement to adjust the display scale
        for (SimulationState state : states) {

            maxX = Math.max(
                    maxX,
                    state.position().x());
        }
// Defines the horizontal boundaries of the region between the plates
        double plateLeft = left + 90;
        double plateRight = right - 20;
// Calculates the horizontal scale in pixels per meter
        horizontalScale =
                (plateRight - plateLeft - 45) / maxX;
// Calculates the vertical scale based on the plate separation
        verticalScale =
                (bottom - top) * 0.72 / plateGap;
// Sets the screen position of the simulation coordinate origin
        originX = plateLeft - 35;
        originY = (top + bottom) / 2;
    }
// Converts a physical x-coordinate into a horizontal screen position
    private double screenX(double x) {
        return originX + x * horizontalScale;
    }
// Converts a physical y-coordinate into a vertical screen position. The subtraction reverses the vertical direction of screen coordinates
    private double screenY(double y) {
        return originY - y * verticalScale;
    }
// Main drawing method that updates all visual elements of the simulation
    public void draw() {

        double width = getWidth();
        double height = getHeight();
// Stops drawing if the canvas has invalid dimensions
        if (width <= 0 || height <= 0) {
            return;
        }
// Recalculates the scale when particle data is available
        if (particle != null) {
            calculateScale();
        }
// Gets the graphics context used to draw on the canvas
        GraphicsContext g = getGraphicsContext2D();

        g.setFill(BACKGROUND);
        g.fillRect(0, 0, width, height);
// Draws the grid, plates, electric field, trajectories, and particle
        drawGrid(g, width, height);
        drawPlates(g, width, height);
        drawElectricField(g, width, height);
// Displays particle trajectories only when the option is enabled
        if (showTrajectory) {
            drawTrajectories(g);
        }

        drawParticle(g);
    }
// Draws the background grid and the horizontal reference axis
    private void drawGrid(
            GraphicsContext g,
            double width,
            double height) {
// Skips grid drawing when the grid display is disabled
        if (!showGrid) {
            return;
        }

        g.setStroke(GRID);
        g.setLineWidth(0.8);
        g.setLineDashes(3, 6);
// Draws vertical dashed grid lines
        for (double x = 40; x < width; x += 45) {
            g.strokeLine(x, 40, x, height - 35);
        }
// Draws horizontal dashed grid lines
        for (double y = 40; y < height; y += 45) {
            g.strokeLine(40, y, width - 25, y);
        }
// Resets the dash pattern before drawing the reference axis
        g.setLineDashes();
        g.setStroke(GRID_AXIS);
        g.setLineWidth(1);

        g.strokeLine(
                40,
                height / 2,
                width - 25,
                height / 2);
    }
// Draws the positive and negative parallel plates
    private void drawPlates(
            GraphicsContext g,
            double width,
            double height) {
// Calculates the vertical center and separation of the plates on screen
        double centerY = height / 2;

        double gapPixels = height * 0.70;

        double upperY = centerY - gapPixels / 2;
        double lowerY = centerY + gapPixels / 2;

        double left = 80 + 90;
        double right = width - 55;
// Draws the two parallel plates and their charge labels
        g.setStroke(PLATE);
        g.setLineWidth(3.5);

        g.strokeLine(left, upperY, right, upperY);
        g.strokeLine(left, lowerY, right, lowerY);

        g.setFill(TEXT_COLOR);
        g.setFont(Font.font("Segoe UI", 16));

        g.fillText("−", left - 28, upperY + 7);
        g.fillText("+", left - 28, lowerY + 7);

        g.setFont(Font.font("Segoe UI", 12));

        g.fillText(
                "Negative plate",
                right - 110,
                upperY - 10);

        g.fillText(
                "Positive plate",
                right - 110,
                lowerY + 22);
    }
// Visualizes the electric field between the parallel plates using arrows
    private void drawElectricField(
            GraphicsContext g,
            double width,
            double height) {
// Skips drawing if the field is unavailable or its display is disabled
        if (!showField || field == null) {
            return;
        }
// Determines the vertical boundaries of the electric field region
        double centerY = height / 2;
        double gapPixels = height * 0.70;

        double upperY = centerY - gapPixels / 2;
        double lowerY = centerY + gapPixels / 2;

        double left = 80 + 90;
        double right = width - 55;

        g.setStroke(FIELD_COLOR);
        g.setFill(FIELD_COLOR);
        g.setLineWidth(1.5);
// Draws evenly spaced field lines across the region between the plates
        for (double x = left + 12; x < right - 5; x += 23) {

            double startY;
            double endY;
// Determines the arrow direction based on the electric field direction
            if (field.getDirection() > 0) {
                startY = lowerY - 8;
                endY = upperY + 8;
            } else {
                startY = upperY + 8;
                endY = lowerY - 8;
            }

            g.strokeLine(x, startY, x, endY);
// Sets the arrow orientation to match the field direction
            double arrowDirection =
                    field.getDirection() > 0 ? 1 : -1;
// Draws an arrowhead at the end of each electric field line
            g.fillPolygon(
                    new double[]{x - 4, x + 4, x},
                    new double[]{
                        endY + 7 * arrowDirection,
                        endY + 7 * arrowDirection,
                        endY
                    },
                    3);
        }
    }
// Draws both analytical and numerical particle trajectories
    private void drawTrajectories(GraphicsContext g) {

        drawPath(g, analytical, ANALYTICAL_COLOR);
        drawPath(g, numerical, NUMERICAL_COLOR);
    }
// Draws the particle path using the provided simulation states and color
    private void drawPath(
            GraphicsContext g,
            List<SimulationState> states,
            Color color) {
// At least two states are required to draw a trajectory segment
        if (states.size() < 2) {
            return;
        }
// Initially selects the last available simulation state
        int lastIndex = states.size() - 1;
// Limits the trajectory to the current simulation time
        if (current != null) {

            lastIndex = 0;
// Finds the last state whose time does not exceed the current time
            for (int i = 0; i < states.size(); i++) {

                if (states.get(i).time() <= current.time()) {
                    lastIndex = i;
                } else {
                    break;
                }
            }
        }
// Sets the trajectory color and line thickness
        g.setStroke(color);
        g.setLineWidth(2.5);
// Connects consecutive particle positions to form the trajectory
        for (int i = 1; i <= lastIndex; i++) {

            Vector2D first =
                    states.get(i - 1).position();

            Vector2D second =
                    states.get(i).position();

            g.strokeLine(
                    screenX(first.x()),
                    screenY(first.y()),
                    screenX(second.x()),
                    screenY(second.y()));
        }
    }
// Draws the charged particle at its current simulation position
    private void drawParticle(GraphicsContext g) {
// Skips particle drawing if the particle or current state is unavailable
        if (particle == null || current == null) {
            return;
        }
// Retrieves the particle's current physical position
        Vector2D position = current.position();
// Converts the particle's physical position into screen coordinates
        double x = screenX(position.x());
        double y = screenY(position.y());
// Selects the particle color according to the sign of its electric charge
        Color particleColor =
                particle.getCharge() >= 0
                        ? POSITIVE_PARTICLE
                        : NEGATIVE_PARTICLE;
// Draws the particle outline and fills it with its charge-dependent color
        g.setStroke(Color.WHITE);
        g.setLineWidth(2);
        g.strokeOval(x - 8, y - 8, 16, 16);

        g.setFill(particleColor);
        g.fillOval(x - 7, y - 7, 14, 14);
// Displays the velocity vector if vector visualization is enabled
        if (showVectors) {
            drawVelocityVector(g, x, y);
        }
    }
// Draws an arrow representing the particle's instantaneous velocity
    private void drawVelocityVector(
            GraphicsContext g,
            double x,
            double y) {
// Retrieves the particle's current velocity vector
        Vector2D velocity = current.velocity();
// Reduces the velocity magnitude to a suitable display scale
        double scale = 0.00005;
// Calculates the endpoint of the velocity vector on the screen
        double endX = x + velocity.x() * scale;
        double endY = y - velocity.y() * scale;
// Sets the appearance of the velocity vector.
        g.setStroke(VECTOR_COLOR);
        g.setLineWidth(2);
// Draws the velocity vector from the particle's position
        g.strokeLine(x, y, endX, endY);
// Draws a small marker at the vector endpoint
        g.setFill(VECTOR_COLOR);
        g.fillOval(endX - 3, endY - 3, 6, 6);
    }
}
