package logiclink.simulator.ui;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.input.MouseEvent;

public class PortNode extends Circle {
    public final PortType direction;

    public PortNode(PortType dir, double x, double y) {
        super(x, y, 5);
        this.direction = dir;
        setFill(Color.RED);

        this.setOnMousePressed(e -> e.consume());
        this.setOnMouseDragged(e -> e.consume());

        this.setOnMouseClicked(e -> {
            fireEvent(new PortEvent(this));
            e.consume();
        });
    }
}