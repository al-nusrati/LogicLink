package logiclink.simulator.ui;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.effect.Glow;

public class Wire extends Path {
    private final PortNode startPort;
    private PortNode endPort;
    private PortNode powerSource;

    private final MoveTo moveTo = new MoveTo();
    private final LineTo lineTo = new LineTo();

    public Wire(PortNode startPort) {
        this.startPort = startPort;
        getElements().addAll(moveTo, lineTo);

        setStrokeWidth(3);
        setStroke(Color.BLACK);
        setMouseTransparent(true);
        updateStart();
        lineTo.setX(moveTo.getX());
        lineTo.setY(moveTo.getY());

        startPort.localToSceneTransformProperty().addListener((obs, o, n) -> updateStart());
    }

    public void attachEnd(PortNode endPort) {
        this.endPort = endPort;
        if (startPort.direction == PortType.OUTPUT) {
            this.powerSource = startPort;
        } else {
            this.powerSource = endPort;
        }

        endPort.localToSceneTransformProperty().addListener((obs, o, n) -> updateEnd());
        updateEnd();
    }

    public void updateStart() {
        if (getParent() == null) return;
        Point2D p = getParent().sceneToLocal(startPort.localToScene(startPort.getCenterX(), startPort.getCenterY()));
        moveTo.setX(p.getX());
        moveTo.setY(p.getY());
    }

    public void updateEnd() {
        if (endPort == null || getParent() == null) return;
        Point2D p = getParent().sceneToLocal(endPort.localToScene(endPort.getCenterX(), endPort.getCenterY()));
        lineTo.setX(p.getX());
        lineTo.setY(p.getY());
    }

    public void updatePreview(double x, double y) {
        lineTo.setX(x);
        lineTo.setY(y);
    }

    public void setPower(boolean hasPower) {
        if (hasPower) {
            setStroke(Color.LIME);
            setEffect(new Glow(0.8));
        } else {
            setStroke(Color.RED);
            setEffect(null);
        }
    }

    public void reset() {
        setStroke(Color.BLACK);
        setEffect(null);
    }

    public PortNode getStartPort() { return startPort; }
    public PortNode getPowerSource() { return powerSource; }
}