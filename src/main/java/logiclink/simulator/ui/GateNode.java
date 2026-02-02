package logiclink.simulator.ui;

import logiclink.simulator.backend.*;
import javafx.scene.*;
import javafx.scene.image.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseButton;

public class GateNode extends Group {
    public LogicNode logic;
    public GateType type;
    private ImageView gateImage;
    private SVGPath customShape;
    private PortNode inA, inB, outC;
    private double offX, offY;
    private boolean isSelected = false;

    public GateNode(GateType type) {
        this.type = type;
        this.logic = LogicGates.create(type);

        if (type == GateType.NOT || type == GateType.SWITCH) {
            customShape = new SVGPath();
            if (type == GateType.NOT) {
                customShape.setContent("M 0 25 L 20 25 M 20 5 L 55 25 L 20 45 Z M 55 25 A 5 5 0 1 1 65 25 A 5 5 0 1 1 55 25 M 65 25 L 80 25");
            } else {
                customShape.setContent("M 0 25 L 25 25 M 55 25 L 80 25 M 25 25 L 55 5");
            }
            customShape.setFill(Color.TRANSPARENT);
            customShape.setStroke(Color.BLACK);
            customShape.setStrokeWidth(3);
            getChildren().add(customShape);
            setupDrag(customShape);

            if (type == GateType.SWITCH) {
                customShape.setOnMouseClicked(e -> {
                    if (e.getButton() == MouseButton.SECONDARY) {
                        ((LogicGates.SwitchNode)logic).toggle();
                        updateVisual();
                    }
                });
            }
        } else {
            try {
                Image img = new Image(getClass().getResourceAsStream("/assets/" + type.img));
                gateImage = new ImageView(img);
                gateImage.setFitWidth(type == GateType.BULB ? 60 : 80);
                gateImage.setFitHeight(50);
                getChildren().add(gateImage);
                setupDrag(gateImage);
            } catch (Exception e) { System.err.println("Asset missing: " + type.img); }
        }

        if (type == GateType.SWITCH) {
            outC = new PortNode(PortType.OUTPUT, 80, 25);
            getChildren().add(outC);
        } else if (type == GateType.BULB) {
            inA = new PortNode(PortType.INPUT, 0, 25);
            getChildren().add(inA);
        } else if (type == GateType.NOT) {
            inA = new PortNode(PortType.INPUT, 0, 25);
            outC = new PortNode(PortType.OUTPUT, 80, 25);
            getChildren().addAll(inA, outC);
        } else {
            inA = new PortNode(PortType.INPUT, 0, 12);
            inB = new PortNode(PortType.INPUT, 0, 38);
            outC = new PortNode(PortType.OUTPUT, 80, 25);
            getChildren().addAll(inA, inB, outC);
        }
    }

    private void setupDrag(Node n) {
        n.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                offX = e.getSceneX() - getLayoutX();
                offY = e.getSceneY() - getLayoutY();
                this.toFront();
                e.consume();
            }
        });
        n.setOnMouseDragged(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                setLayoutX(e.getSceneX() - offX);
                setLayoutY(e.getSceneY() - offY);
                e.consume();
            }
        });
    }

    public void setSelected(boolean selected) {
        this.isSelected = selected;
        Node target = (customShape != null) ? customShape : gateImage;
        if (target == null) return;
        if (selected) {
            DropShadow glow = new DropShadow(15, Color.DODGERBLUE);
            glow.setSpread(0.1);
            target.setEffect(glow);
        } else {
            target.setEffect(null);
            updateVisual();
        }
    }

    public void updateVisual() {
        if (isSelected) return;
        boolean state = logic.getOutput();
        Node target = (customShape != null) ? customShape : gateImage;
        if (target == null) return;

        if ((type == GateType.BULB || type == GateType.SWITCH) && state) {
            DropShadow glow = new DropShadow(20, type == GateType.BULB ? Color.YELLOW : Color.LIME);
            glow.setSpread(0.4);
            target.setEffect(glow);
            if (type == GateType.SWITCH) customShape.setStroke(Color.LIME);
        } else {
            target.setEffect(null);
            if (type == GateType.SWITCH) customShape.setStroke(Color.BLACK);
        }
    }

    public void resetVisual() {
        isSelected = false;
        Node target = (customShape != null) ? customShape : gateImage;
        if (target != null) target.setEffect(null);
        if (type == GateType.SWITCH) customShape.setStroke(Color.BLACK);
    }

    public PortNode getInA() { return inA; }
    public PortNode getInB() { return inB; }
}