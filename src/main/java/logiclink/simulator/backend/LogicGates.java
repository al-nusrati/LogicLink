package logiclink.simulator.backend;

import logiclink.simulator.ui.GateType;

public class LogicGates {
    public static LogicNode create(GateType t) {
        return switch(t) {
            case AND -> new AndGate();
            case OR -> new OrGate();
            case NAND -> new NandGate();
            case NOR -> new NorGate();
            case NOT -> new NotGate();
            case SWITCH -> new SwitchNode();
            case BULB -> new BulbNode();
        };
    }

    public static class AndGate extends LogicNode {
        public void calculate() { output = (inputA != null && inputA.getOutput()) && (inputB != null && inputB.getOutput()); }
    }
    public static class OrGate extends LogicNode {
        public void calculate() { output = (inputA != null && inputA.getOutput()) || (inputB != null && inputB.getOutput()); }
    }
    public static class NandGate extends LogicNode {
        public void calculate() { output = !((inputA != null && inputA.getOutput()) && (inputB != null && inputB.getOutput())); }
    }
    public static class NorGate extends LogicNode {
        public void calculate() { output = !((inputA != null && inputA.getOutput()) || (inputB != null && inputB.getOutput())); }
    }
    public static class NotGate extends LogicNode {
        public void calculate() { output = (inputA != null) ? !inputA.getOutput() : true; }
    }
    public static class SwitchNode extends LogicNode {
        public void toggle() { output = !output; }
        public void setManualState(boolean s) { output = s; }
        public void calculate() {}
    }
    public static class BulbNode extends LogicNode {
        public void calculate() { output = (inputA != null && inputA.getOutput()); }
    }
}