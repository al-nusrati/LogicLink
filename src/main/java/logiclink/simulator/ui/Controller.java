package logiclink.simulator.ui;

import logiclink.simulator.backend.CircuitManager;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.input.KeyCode;
import javafx.stage.FileChooser;
import java.io.*;
import java.util.*;

public class Controller {
    @FXML private Pane workspace;
    @FXML private Button btnRun;
    @FXML private SVGPath runIcon;

    private final List<GateNode> gates = new ArrayList<>();
    private final List<Wire> wires = new ArrayList<>();
    private CircuitManager circuitManager;
    private Wire activeWire;
    private GateNode selectedGate;
    private boolean isSimulationRunning = false;

    public ToolType activeTool = ToolType.Select;
    private GateType activeGate = GateType.AND;

    public void initialize() {
        circuitManager = new CircuitManager();
        workspace.setFocusTraversable(true);

        workspace.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                if (activeWire != null) { workspace.getChildren().remove(activeWire); activeWire = null; }
                activeTool = ToolType.Select; deselectAll();
            }
            if (e.getCode() == KeyCode.DELETE || e.getCode() == KeyCode.BACK_SPACE) deleteSelected();
        });

        new AnimationTimer() {
            @Override public void handle(long now) {
                if (isSimulationRunning) {
                    circuitManager.update();
                    for (Wire w : wires) if(w.getPowerSource()!=null) w.setPower(((GateNode)w.getPowerSource().getParent()).logic.getOutput());
                    for (GateNode g : gates) g.updateVisual();
                }
            }
        }.start();

        workspace.setOnMouseClicked(e -> {
            workspace.requestFocus();
            if (e.getTarget() == workspace) {
                if (activeTool == ToolType.Gate) {
                    GateNode g = new GateNode(activeGate);
                    g.setLayoutX(e.getX() - 40); g.setLayoutY(e.getY() - 25);
                    spawnGate(g);
                    activeTool = ToolType.Select; select(g);
                } else deselectAll();
            } else {
                javafx.scene.Node node = (javafx.scene.Node) e.getTarget();
                while (node != null && !(node instanceof GateNode) && node != workspace) node = node.getParent();
                if (node instanceof GateNode) select((GateNode) node);
            }
        });

        workspace.addEventHandler(PortEvent.PORT_CLICKED, e -> {
            if (activeTool != ToolType.Wire) return;
            if (activeWire == null) {
                activeWire = new Wire(e.port); workspace.getChildren().add(activeWire);
                activeWire.updateStart(); Point2D p = workspace.sceneToLocal(e.port.localToScene(e.port.getCenterX(), e.port.getCenterY()));
                activeWire.updatePreview(p.getX(), p.getY());
            } else if (activeWire.getStartPort().direction != e.port.direction) {
                activeWire.attachEnd(e.port); wires.add(activeWire);
                GateNode s = (GateNode)((activeWire.getStartPort().direction==PortType.OUTPUT?activeWire.getStartPort():e.port).getParent());
                GateNode t = (GateNode)((activeWire.getStartPort().direction==PortType.INPUT?activeWire.getStartPort():e.port).getParent());
                if((activeWire.getStartPort().direction==PortType.INPUT?activeWire.getStartPort():e.port) == t.getInA()) t.logic.setInputA(s.logic);
                else t.logic.setInputB(s.logic);
                activeWire = null;
            }
            e.consume();
        });
        workspace.setOnMouseMoved(e -> { if (activeWire != null) activeWire.updatePreview(e.getX(), e.getY()); });
    }

    private void spawnGate(GateNode g) {
        workspace.getChildren().add(g);
        gates.add(g);
        circuitManager.addNode(g.logic);
    }

    private void select(GateNode g) { deselectAll(); selectedGate = g; g.setSelected(true); }
    private void deselectAll() { if(selectedGate != null) selectedGate.setSelected(false); selectedGate = null; }
    private void deleteSelected() { if (selectedGate != null) { circuitManager.removeNode(selectedGate.logic); workspace.getChildren().remove(selectedGate); gates.remove(selectedGate); selectedGate = null; } }

    @FXML public void toggleSimulation() {
        isSimulationRunning = !isSimulationRunning;
        btnRun.setStyle(isSimulationRunning ? "-fx-background-color: #a0ffa0; -fx-border-color: #00aa00; -fx-border-width: 2px;" : "");
        if (runIcon != null) runIcon.setFill(isSimulationRunning ? Color.web("#00aa00") : Color.web("#333333"));
        if (!isSimulationRunning) { for (Wire w : wires) w.reset(); for (GateNode g : gates) g.resetVisual(); }
    }

    @FXML public void saveCircuit() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Save Logic Design");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("LogicLink Files (*.txt)", "*.txt"));
        File file = fc.showSaveDialog(workspace.getScene().getWindow());
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(file)) {
                for (GateNode g : gates) {
                    writer.println("GATE," + g.type.name() + "," + g.getLayoutX() + "," + g.getLayoutY());
                }
                System.out.println("Saved to: " + file.getName());
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    @FXML public void loadCircuit() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Open Logic Design");
        File file = fc.showOpenDialog(workspace.getScene().getWindow());
        if (file != null) {
            workspace.getChildren().clear();
            gates.clear();
            wires.clear();
            circuitManager.clearAll();

            try (Scanner scanner = new Scanner(file)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    String[] parts = line.split(",");
                    if (parts[0].equals("GATE")) {
                        GateType type = GateType.valueOf(parts[1]);
                        GateNode g = new GateNode(type);
                        g.setLayoutX(Double.parseDouble(parts[2]));
                        g.setLayoutY(Double.parseDouble(parts[3]));
                        spawnGate(g);
                    }
                }
                System.out.println("Loaded: " + file.getName());
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public void andToggle() { activeTool = ToolType.Gate; activeGate = GateType.AND; }
    public void orToggle() { activeTool = ToolType.Gate; activeGate = GateType.OR; }
    public void nandToggle() { activeTool = ToolType.Gate; activeGate = GateType.NAND; }
    public void norToggle() { activeTool = ToolType.Gate; activeGate = GateType.NOR; }
    public void notToggle() { activeTool = ToolType.Gate; activeGate = GateType.NOT; }
    public void switchToggle() { activeTool = ToolType.Gate; activeGate = GateType.SWITCH; }
    public void bulbToggle() { activeTool = ToolType.Gate; activeGate = GateType.BULB; }
    public void wireToggle() { activeTool = ToolType.Wire; }
    public void selToggle() { activeTool = ToolType.Select; }
}