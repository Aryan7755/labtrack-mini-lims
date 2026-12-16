package com.labtrack.service;

import com.labtrack.model.*;
import lombok.Value;
import java.util.*;
import static com.labtrack.model.Role.*;
import static com.labtrack.model.SampleStatus.*;

public final class SampleStateMachine {
    @Value public static class Transition {
        SampleStatus from; SampleStatus to; Set<Role> roles; String label; boolean needsReason;
    }

    private static final List<Transition> ALL = List.of(
        new Transition(RECEIVED, IN_TESTING, EnumSet.of(ANALYST, ADMIN), "Start testing", false),
        new Transition(IN_TESTING, REVIEWED, EnumSet.of(REVIEWER, ADMIN), "Mark reviewed", false),
        new Transition(REVIEWED, APPROVED, EnumSet.of(APPROVER, ADMIN), "Approve", false),
        new Transition(REVIEWED, IN_TESTING, EnumSet.of(REVIEWER, APPROVER, ADMIN), "Reject (back to testing)", true));

    public static Optional<Transition> find(SampleStatus from, SampleStatus to) {
        return ALL.stream().filter(t -> t.getFrom() == from && t.getTo() == to).findFirst();
    }
    public static List<Transition> availableFor(SampleStatus from, Role role) {
        return ALL.stream().filter(t -> t.getFrom() == from && t.getRoles().contains(role)).toList();
    }
    private SampleStateMachine() {}
}
