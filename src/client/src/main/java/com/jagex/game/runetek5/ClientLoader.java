package com.jagex.game.runetek5;

import javax.swing.*;
import java.applet.Applet;
import java.awt.*;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Properties;


import com.jagex.game.runetek5.client.config.LaunchConfig;
import com.jagex.game.runetek5.client.runelite.DeobGameClient;
import com.jagex.game.runetek5.client.runelite.RuneLiteBootstrap;
import com.jagex.game.runetek5.deob.client;
import com.jagex.game.runetek5.sign.SignLink;

import com.jagex.game.runetek5.client.bootstrap.ShellBootstrap;
public class  ClientLoader extends Applet {

    public static String world;
    public static String serverIp = LaunchConfig.serverHost();
    public JFrame frame;
    public static final String version = "0.1_a1";
    private final JPanel jp = new JPanel();

    public static Properties aProperties1 = new Properties();
    public static void main(final String[] strings) {
        RuneLiteBootstrap.setEnabled(shellRequested(strings));
        new ClientLoader("1");
    }

    /**
     * Whether this launch should bring up the RuneLite shell.
     *
     * <p>The shell is the client's shell: it owns the window and the sidebar,
     * so it is what a plain launch gets. {@code --vanilla} opts out and keeps
     * the old frame for comparison; {@code --runelite} is still accepted so an
     * existing launch configuration keeps working.
     */
    static boolean shellRequested(final String[] args) {
        return !hasFlag(args, "--vanilla");
    }

    /**
     * Whether a boolean launch flag is present.
     *
     * <p>Only flags this launcher understands are read here; everything else is
     * left alone, because the loader is also started by the desktop launcher
     * with its own argument list.
     */
    private static boolean hasFlag(final String[] args, final String flag) {
        if (args == null) {
            return false;
        }
        for (final String arg : args) {
            if (flag.equals(arg)) {
                return true;
            }
        }
        return false;
    }

    public ClientLoader(final String string) {
        try {
            world = string;
            setParams();
            // With the shell on, it owns the window: the game is hosted in its
            // game panel, so the vanilla frame is never created. The game applet
            // it hosts has to exist first, because the launcher hands it to
            // SignLink and the game builds its canvas inside it.
            final DeobGameClient shell = RuneLiteBootstrap.createFacadeIfEnabled();
            if (shell == null) {
                openFrame();
            }
            final Applet host = shell == null ? this : shell;
            final SignLink signlink = new SignLink(host, 32, "runescape", 31);
            ShellBootstrap.install(signlink);
            final client var_client = new client();
            if (shell == null) {
                var_client.init();
            } else {
                // The shell's game panel calls init()/start() on the facade once
                // its frame exists, the same way RuneLite starts its own client.
                RuneLiteBootstrap.startShell(var_client, this);
            }
        } catch (final Exception exception) {
            exception.printStackTrace();
        }
    }

    /** The vanilla window, used whenever the RuneLite shell is not hosting. */
    private void openFrame() {
        frame = new JFrame("open592 client - version: " + version);
        frame.setLayout(new BorderLayout());
        frame.setResizable(true);
        jp.setLayout(new BorderLayout());
        jp.add(this);
        jp.setPreferredSize(new Dimension(765, 503));
        frame.getContentPane().add(jp, "Center");
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private void setParams() {
        aProperties1.put("java_arguments", "-Xmx512m -Dsun.java2d.noddraw=true");
        aProperties1.put("colourid", "0");
        aProperties1.put("worldid", world);
        aProperties1.put("modewhere", "0");
        aProperties1.put("modewhat", "0");
        aProperties1.put("lang", "0");
        aProperties1.put("objecttag", "0");
        aProperties1.put("js", "1");
        aProperties1.put("game", "0");
        aProperties1.put("affid", "0");
        aProperties1.put("advert", "1");
        aProperties1.put("settings", "wwGlrZHF5gJcZl7tf7KSRh0MZLhiU0gI0xDX6DwZ-Qk");
        aProperties1.put("country", "0");
        aProperties1.put("haveie6", "0");
        aProperties1.put("havefirefox", "1");
        aProperties1.put("cookieprefix", "");
        aProperties1.put("cookiehost", ".runescape.com");
        aProperties1.put("cachesubdirid", "0");
        aProperties1.put("crashurl", "");
        aProperties1.put("unsignedurl", "");
        aProperties1.put("sitesettings_member", "1");
        aProperties1.put("frombilling", "false");
        aProperties1.put("sskey", "");
        aProperties1.put("force64mb", "false");
        aProperties1.put("worldflags", "8");
    }

    @Override
    public String getParameter(final String string) {
        return (String) aProperties1.get(string);
    }

    @Override
    public URL getCodeBase() {
        URL url;
        try {
            url = new URL("http://" + serverIp);
        } catch (final MalformedURLException malformedurlexception) {
            malformedurlexception.printStackTrace();
            return null;
        }
        return url;
    }

    @Override
    public URL getDocumentBase() {
        return getCodeBase();
    }
}
