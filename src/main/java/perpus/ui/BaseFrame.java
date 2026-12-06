package perpus.ui;

import javax.swing.JInternalFrame;

abstract class BaseFrame extends JInternalFrame {
    BaseFrame(String title, int w, int h) {
        super(title, true, true, true, true);
        setSize(w, h);
    }
}
