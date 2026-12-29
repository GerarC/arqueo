package io.github.gerarc.arqueo.pluginrunner.runner;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;

import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * The main class of the child process of an isolated plugin: {@code PluginRunner <entry class>}. It creates the entry
 * class, calls {@code register} with a context that forwards everything to Arqueo, and then waits to be stopped. The
 * standard output is the wire to Arqueo, so whatever the plugin prints goes to the error stream instead.
 */
public final class PluginRunner {

    private PluginRunner() {
    }

    public static void main(String[] args) throws Exception {
        PrintStream wire = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        System.setOut(System.err);
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        RemoteContext context = new RemoteContext(wire);
        Thread reader = Thread.ofPlatform().name("arqueo-runner-reader").daemon(true).start(() -> context.read(in));
        ArqueoPlugin plugin;
        try {
            context.awaitHello();
            plugin = (ArqueoPlugin) Class.forName(args[0]).getDeclaredConstructor().newInstance();
            plugin.register(context);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            context.failed(e);
            System.exit(2);
            return;
        } catch (Throwable e) {
            context.failed(e);
            System.exit(2);
            return;
        }
        context.registered();
        // Arqueo closing the pipe or saying stop ends the process: a plugin never outlives the application.
        reader.join();
        try {
            plugin.unregister();
        } catch (RuntimeException _) {
            // exiting anyway
        }
        System.exit(0);
    }
}
