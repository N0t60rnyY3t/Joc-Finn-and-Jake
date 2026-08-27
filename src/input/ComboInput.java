package input;
//clasa creata in sapt 9
import java.awt.event.KeyEvent;

public class ComboInput {
    private boolean finnAttacking = false;
    private boolean jakeAttacking = false;

    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_F)   finnAttacking = true;
        if (keyCode == KeyEvent.VK_SPACE) jakeAttacking = true;
    }

    public void keyReleased(int keyCode) {
        if (keyCode == KeyEvent.VK_F)   finnAttacking = false;
        if (keyCode == KeyEvent.VK_SPACE) jakeAttacking = false;
    }

    // true doar daca amandoi ataca simultan
    public boolean bothAttacking() {
        return finnAttacking && jakeAttacking;
    }
}

/*
Mica explicatie:
ce face treaba asta e ca detecteaza daca doua taste sunt apasate simultan
este biblioteca KeyEvents care ajuta la actiunea asta: vf.f devine true cand apesi pe tasta f samd

ma rog si la keyreleased teoretic e functie pentru momentul cand ridici degetul de pe tasta

*/
