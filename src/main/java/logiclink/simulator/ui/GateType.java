package logiclink.simulator.ui;
public enum GateType {
    AND("AND.png"), OR("OR.png"), NAND("NAND.png"), NOR("NOR.png"), NOT("NOT.png"), SWITCH("SWITCH.png"), BULB("BULB.png");
    public final String img;
    GateType(String i) { this.img = i; }
}