package dev.drygo.aevum.action;

import java.util.List;

// One configured action block: an id, a set of conditions, and the actions to run when they all pass.
public final class ActionGroup {
    private final String id;
    private final List<String> conditions;
    private final List<String> actions;

    public ActionGroup(String id, List<String> conditions, List<String> actions) {
        this.id         = id;
        this.conditions = List.copyOf(conditions);
        this.actions    = List.copyOf(actions);
    }

    public String id()                 { return id; }
    public List<String> conditions()   { return conditions; }
    public List<String> actions()      { return actions; }
}
