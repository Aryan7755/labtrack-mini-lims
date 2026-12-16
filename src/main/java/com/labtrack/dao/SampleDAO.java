package com.labtrack.dao;

import com.labtrack.model.*;
import com.labtrack.util.Jdbc;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class SampleDAO {
    static Sample map(ResultSet r) throws SQLException {
        Sample s = new Sample();
        s.setId(r.getLong("id")); s.setSampleCode(r.getString("sample_code"));
        s.setMaterial(r.getString("material")); s.setBatchNo(r.getString("batch_no"));
        s.setReceivedAt(r.getObject("received_at", LocalDateTime.class));
        s.setStatus(SampleStatus.valueOf(r.getString("status")));
        s.setCreatedBy(r.getLong("created_by"));
        s.setCreatedAt(r.getObject("created_at", LocalDateTime.class));
        return s;
    }
    public long insert(Connection c, Sample s) throws SQLException {
        return Jdbc.insert(c, "INSERT INTO samples (sample_code,material,batch_no,received_at,status,created_by) VALUES (?,?,?,?,?,?)",
            s.getSampleCode(), s.getMaterial(), s.getBatchNo(), s.getReceivedAt(), s.getStatus().name(), s.getCreatedBy());
    }
    public Optional<Sample> findById(Connection c, long id) throws SQLException {
        return Jdbc.one(c, "SELECT * FROM samples WHERE id=?", SampleDAO::map, id);
    }
    public Optional<Sample> findByCode(Connection c, String code) throws SQLException {
        return Jdbc.one(c, "SELECT * FROM samples WHERE sample_code=?", SampleDAO::map, code);
    }
    private static final String FILTER =
        " WHERE (?='' OR sample_code LIKE ? OR material LIKE ? OR batch_no LIKE ?) AND (? IS NULL OR status=?)";
    private Object[] f(String q, SampleStatus st) {
        String like = "%" + q + "%"; String s = st == null ? null : st.name();
        return new Object[]{q, like, like, like, s, s};
    }
    public List<Sample> search(Connection c, String q, SampleStatus st, int offset, int limit) throws SQLException {
        Object[] a = Arrays.copyOf(f(q, st), 8);
        a[6] = limit; a[7] = offset;
        return Jdbc.query(c, "SELECT * FROM samples" + FILTER + " ORDER BY id DESC LIMIT ? OFFSET ?", SampleDAO::map, a);
    }
    public long count(Connection c, String q, SampleStatus st) throws SQLException {
        return Jdbc.query(c, "SELECT COUNT(*) FROM samples" + FILTER, r -> r.getLong(1), f(q, st)).get(0);
    }
    public long countByYear(Connection c, int year) throws SQLException {
        return Jdbc.query(c, "SELECT COUNT(*) FROM samples WHERE YEAR(created_at)=?", r -> r.getLong(1), year).get(0);
    }
    public void updateDetails(Connection c, Sample s) throws SQLException {
        Jdbc.update(c, "UPDATE samples SET material=?, batch_no=?, received_at=? WHERE id=?",
            s.getMaterial(), s.getBatchNo(), s.getReceivedAt(), s.getId());
    }
    public void updateStatus(Connection c, long id, SampleStatus st) throws SQLException {
        Jdbc.update(c, "UPDATE samples SET status=? WHERE id=?", st.name(), id);
    }

    public boolean updateStatusIf(Connection c, long id, SampleStatus from, SampleStatus to) throws SQLException {
        return Jdbc.update(c, "UPDATE samples SET status=? WHERE id=? AND status=?", to.name(), id, from.name()) == 1;
    }
}
