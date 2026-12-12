
package controller;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

public class InputController {

    private final Set<Integer> pressedKeys = new HashSet<>();

    public InputController(JComponent component) {

        // WASD
        bindKey(component, KeyEvent.VK_W);
        bindKey(component, KeyEvent.VK_A);
        bindKey(component, KeyEvent.VK_S);
        bindKey(component, KeyEvent.VK_D);

        // Arrow keys
        bindKey(component, KeyEvent.VK_UP);
        bindKey(component, KeyEvent.VK_DOWN);
        bindKey(component, KeyEvent.VK_LEFT);
        bindKey(component, KeyEvent.VK_RIGHT);

        // Tombol interaksi
        bindKey(component, KeyEvent.VK_E);
    }

    private void bindKey(JComponent component, int keyCode) {

        String keyName = "KEY_" + keyCode;

        component.getInputMap(
            JComponent.WHEN_IN_FOCUSED_WINDOW
        ).put(
            KeyStroke.getKeyStroke(keyCode, 0, false),
            keyName + "_PRESSED"
        );

        component.getActionMap().put(
            keyName + "_PRESSED",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    pressedKeys.add(keyCode);
                }
            }
        );

        component.getInputMap(
            JComponent.WHEN_IN_FOCUSED_WINDOW
        ).put(
            KeyStroke.getKeyStroke(keyCode, 0, true),
            keyName + "_RELEASED"
        );

        component.getActionMap().put(
            keyName + "_RELEASED",
            new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    pressedKeys.remove(keyCode);
                }
            }
        );
    }

    public boolean isUp() {
        return pressedKeys.contains(KeyEvent.VK_W)
            || pressedKeys.contains(KeyEvent.VK_UP);
    }

    public boolean isDown() {
        return pressedKeys.contains(KeyEvent.VK_S)
            || pressedKeys.contains(KeyEvent.VK_DOWN);
    }

    public boolean isLeft() {
        return pressedKeys.contains(KeyEvent.VK_A)
            || pressedKeys.contains(KeyEvent.VK_LEFT);
    }

    public boolean isRight() {
        return pressedKeys.contains(KeyEvent.VK_D)
            || pressedKeys.contains(KeyEvent.VK_RIGHT);
    }

    public boolean isInteract() {
        return pressedKeys.contains(KeyEvent.VK_E);
    }
    
    // Menghentikan seluruh input keyboard
public void clearPressedKeys() {
    pressedKeys.clear();
}

}
