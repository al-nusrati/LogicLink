package logiclink.simulator.ui;
import javafx.event.*;
public class PortEvent extends Event {
    public static final EventType<PortEvent> PORT_CLICKED = new EventType<>(ANY, "PORT_CLICKED");
    public final PortNode port;
    public PortEvent(PortNode p) { super(PORT_CLICKED); this.port = p; }
}