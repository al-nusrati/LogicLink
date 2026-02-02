package logiclink.simulator.fpga;
import com.fazecast.jSerialComm.SerialPort;
import java.io.InputStream;
import java.io.OutputStream;

public class FPGAHandler {
    private SerialPort port;
    private InputStream in;
    private OutputStream out;

    public boolean connect(String portName) {
        try {
            port = SerialPort.getCommPort(portName);
            port.setBaudRate(9600);
            if (port.openPort()) {
                port.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, 20, 0);
                in = port.getInputStream();
                out = port.getOutputStream();
                System.out.println("SUCCESS: FPGA Connected.");
                return true;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    public int readSwitches() {
        if (port == null || !port.isOpen()) return -1;
        try {
            if (port.bytesAvailable() >= 2) {
                byte[] buffer = new byte[2];
                port.readBytes(buffer, 2);
                return ((buffer[0] & 0xFF) << 8) | (buffer[1] & 0xFF);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return -1;
    }

    public void sendResult(boolean isHigh) {
        if (port == null || !port.isOpen()) return;
        try {
            out.write(isHigh ? (byte)'1' : (byte)'0');
            out.flush();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public boolean isConnected() { return port != null && port.isOpen(); }
}