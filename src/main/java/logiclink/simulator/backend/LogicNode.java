package logiclink.simulator.backend;
public abstract class LogicNode {
    protected boolean output = false;
    protected LogicNode inputA, inputB;
    public boolean getOutput() { return output; }
    public void setInputA(LogicNode n) { inputA = n; }
    public void setInputB(LogicNode n) { inputB = n; }
    public abstract void calculate();
}