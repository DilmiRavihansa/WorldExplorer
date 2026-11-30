package com.worldexplorer.peripherals.screens;

import com.worldexplorer.auth.AuthService;
import com.worldexplorer.auth.MySqlUserRepository;
import com.worldexplorer.db.MySqlDatabase;
import com.worldexplorer.auth.SessionManager;
import com.worldexplorer.engine.FishServer;
import com.worldexplorer.engine.GameServer;
import com.worldexplorer.engine.MySqlScoreRepository;
import com.worldexplorer.peripherals.ui.Theme;

import javax.swing.*;
import java.nio.file.Path;

/**
 * Start-up class (run this one). It is the "composition root": the only place where the concrete
 * services are created and plugged into the window. The window starts on the login screen,
 * or goes straight to the mode screen if a "Remember me" cookie is still valid.
 *
 * Generative AI disclosure: OpenAI Codex assisted with reviewing the source
 * code, drafting the technical report, writing a temporary test harness for
 * the game engine, and adding source documentation comments.
 */
public class LoginGUI {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIManager.put("OptionPane.messageFont", Theme.plain(15));
            UIManager.put("OptionPane.buttonFont", Theme.bold(14));
            // dark dialogs to match the game
            UIManager.put("OptionPane.background", Theme.CARD);
            UIManager.put("Panel.background", Theme.CARD);
            UIManager.put("OptionPane.messageForeground", Theme.TEXT);
            UIManager.put("Label.foreground", Theme.TEXT);
            UIManager.put("Button.background", Theme.CARD_HI);
            UIManager.put("Button.foreground", Theme.TEXT);
            UIManager.put("TextField.background", Theme.INPUT_BG);
            UIManager.put("TextField.foreground", Theme.TEXT);
            UIManager.put("TextField.caretForeground", Theme.TEAL);
            UIManager.put("PopupMenu.background", Theme.CARD);
            UIManager.put("PopupMenu.border", javax.swing.BorderFactory.createLineBorder(Theme.BORDER));
            UIManager.put("MenuItem.selectionBackground", Theme.CARD_HI);
            UIManager.put("MenuItem.selectionForeground", Theme.TEAL);
            MySqlDatabase database = new MySqlDatabase();
            SessionManager sessions = new SessionManager(Path.of("mysql-session.cookie"), Path.of("mysql-sessions.db"));
            new GameGUI(new AuthService(new MySqlUserRepository(database)), sessions,
                    new GameServer(), new FishServer(), new MySqlScoreRepository(database)).setVisible(true);
        });
    }
}
