package logiclink.simulator.backend;

import logiclink.simulator.fpga.FPGAHandler;
import java.util.*;

public class CircuitManager {
    private final List<LogicNode> nodes = new ArrayList<>();
    private final List<LogicGates.SwitchNode> hwSwitches = new ArrayList<>();
    private final FPGAHandler fpga = new FPGAHandler();

    public boolean startFPGA(String p) { return fpga.connect(p); }

    public void addNode(LogicNode n) {
        nodes.add(n);
        if (n instanceof LogicGates.SwitchNode) hwSwitches.add((LogicGates.SwitchNode)n);
    }

    public void removeNode(LogicNode n) {
        nodes.remove(n);
        hwSwitches.remove(n);
    }

    public void clearAll() {
        nodes.clear();
        hwSwitches.clear();
    }

    public void update() {
        if (fpga.isConnected()) {
            int d = fpga.readSwitches();
            if (d != -1) for (int i=0; i<hwSwitches.size() && i<16; i++)
                hwSwitches.get(i).setManualState(((d >> i) & 1) == 1);
        }
        for (LogicNode n : nodes) n.calculate();
        if (!nodes.isEmpty() && fpga.isConnected())
            fpga.sendResult(nodes.get(nodes.size()-1).getOutput());
    }

    public boolean isFpgaConnected() { return fpga.isConnected(); }
}