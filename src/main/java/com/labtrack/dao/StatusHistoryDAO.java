package com.labtrack.dao;

import com.labtrack.model.*;
import com.labtrack.util.Jdbc;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class StatusHistoryDAO {
    public void insert(Connection c, long sampleId, SampleStatus from, SampleStatus to, long userId, String reason) throws SQLException {
        Jdbc.update(c, "INSERT INTO sample_status_history (sample_id,from_status,to_status,changed_by,reason) VALUES (?,?,?,?,?)",
            sampleId, from == null ? null : from.name(), to.name(), userId, reason);
    }
    public List<StatusChange> findBySample(Connection c, long sampleId) throws SQLException {
        return Jdbc.query(c, "SELECT h.*, u.full_name FROM sample_status_history h JOIN users u ON u.id=h.changed_by WHERE h.sample_id=? ORDER BY h.id",
            r -> {
                StatusChange s = new StatusChange();
                s.setId(r.getLong("id")); s.setSampleId(r.getLong("sample_id"));
                s.setFromStatus(r.getString("from_status")); s.setToStatus(r.getString("to_status"));
                s.setChangedByName(r.getString("full_name")); s.setReason(r.getString("reason"));
                s.setChangedAt(r.getObject("changed_at", LocalDateTime.class));
                return s;
            }, sampleId);
    }
}
