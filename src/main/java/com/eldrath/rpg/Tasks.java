package com.eldrath.rpg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Agendador simples de tarefas em ticks do servidor. */
public final class Tasks {
    private Tasks() {}

    private static final class Task {
        int delay; final Runnable run;
        Task(int d, Runnable r) { delay = d; run = r; }
    }

    private static final List<Task> TASKS = new ArrayList<>();
    private static final List<Task> NEW = new ArrayList<>();

    public static void later(int ticks, Runnable r) { NEW.add(new Task(Math.max(0, ticks), r)); }

    public static void tick() {
        if (!NEW.isEmpty()) { TASKS.addAll(NEW); NEW.clear(); }
        Iterator<Task> it = TASKS.iterator();
        List<Runnable> due = new ArrayList<>();
        while (it.hasNext()) {
            Task t = it.next();
            if (t.delay-- <= 0) { due.add(t.run); it.remove(); }
        }
        for (Runnable r : due) {
            try { r.run(); } catch (Exception ex) { com.eldrath.EldrathMod.LOGGER.warn("Erro em tarefa agendada", ex); }
        }
    }

    public static void clear() { TASKS.clear(); NEW.clear(); }
}
