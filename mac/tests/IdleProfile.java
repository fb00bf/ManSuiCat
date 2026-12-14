package com.group_finity.mascot;

import java.awt.Point;
import java.lang.management.ManagementFactory;

/** Optional, comparable idle measurement. Run in a disposable copy of the pack. */
public final class IdleProfile {
    public static void main(String[] args) throws Exception {
        try {
            var app = Main.getInstance();
            var process = (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
            app.getProperties().setProperty("Scaling", "0.8");
            app.getProperties().setProperty("Throwing", "false");
            if (!app.loadConfiguration("Neuron")) throw new AssertionError("Pack not loaded");
            var env = NativeFactory.getInstance().getEnvironment();
            env.tick();
            var seats = new java.util.LinkedHashMap<Mascot, Point>();
            var poses = new java.util.HashMap<Mascot, com.group_finity.mascot.behavior.Behavior>();
            var screen = env.getScreen();
            for (int i = 0; i < 4; i++) {
                var pet = new Mascot("Neuron");
                int x = screen.getLeft() + screen.getWidth() / 4 + i * Math.min(120, screen.getWidth() / 8);
                var seat = new Point(x, pet.getEnvironment().groundAt(x, screen.getBottom()));
                pet.setAnchor(new Point(seat));
                pet.setBehavior(app.getConfiguration("Neuron").buildBehavior("SitDown"));
                app.getManager().add(pet);
                seats.put(pet, seat);
                poses.put(pet, pet.getBehavior());
            }
            app.getManager().start();
            Thread.sleep(3000);
            System.gc();
            Thread.sleep(1000);
            var first = seats.keySet().iterator().next();
            int start = first.getTime();
            long wall = System.nanoTime(), cpu = process.getProcessCpuTime();
            long bytes = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
            Thread.sleep(8000);
            app.getManager().stop();
            for (var pet : seats.keySet()) {
                if (pet.getBehavior() != poses.get(pet) || !pet.getAnchor().equals(seats.get(pet))) {
                    throw new AssertionError("Idle test interrupted " + seats.get(pet) + " -> " + pet.getAnchor() + " " + pet.getBehavior());
                }
            }
            System.out.printf("4 pets, %d ticks, CPU %.2f%% of one core, live heap %.2f MiB%n",
                    first.getTime() - start, (process.getProcessCpuTime() - cpu) * 100.0 / (System.nanoTime() - wall),
                    bytes / 1048576.0);
        } catch (Throwable error) {
            error.printStackTrace();
            System.exit(1);
        }
        System.exit(0);
    }
}
